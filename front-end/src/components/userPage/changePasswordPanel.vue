<script setup>
import { computed, nextTick, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {updatePasswordApi, requestPasswordChangeCodeApi, updatePasswordByEmailCodeApi,} from '@/api/user'

const props = defineProps({
  user: {
    type: Object,
    default: () => ({}),
  },
})

const CODE_LENGTH = 8
const route = useRoute()
const router = useRouter()
const methods = ['password', 'email']

const methodStorageKey = computed(() =>
  props.user?.id ? `userPagePasswordMethod:${props.user.id}` : null
)

const method = computed(() => {
  const selected = route.query.method
  if (route.query.section === 'password' && methods.includes(selected)) {
    return selected
  }
  try {
    const key = methodStorageKey.value
    const saved = key ? sessionStorage.getItem(key) : null
    if (methods.includes(saved)) return saved
  } catch {
    // The URL still works when session storage is unavailable.
  }

  return 'password'
})

watch(
  [() => route.query, methodStorageKey],
  ([query, key]) => {
    if (!key || query.section !== 'password' || !methods.includes(query.method)) return

    try {
      sessionStorage.setItem(key, query.method)
    } catch {
      // The URL still works when session storage is unavailable.
    }
  },
  { immediate: true }
)

const form = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const visible = reactive({
  currentPassword: false,
  newPassword: false,
  confirmPassword: false,
})

const codeDigits = ref(Array(CODE_LENGTH).fill(''))
const codeInputRefs = []
const codeSent = ref(false)
const challengeId = ref('')

const now = ref(Date.now())
const resendAt = ref(0)
const expiresAt = ref(0)

const requestingCode = ref(false)
const updatingPassword = ref(false)

const feedback = ref('')
const feedbackType = ref('info')

let countdownTimer = null

const email = computed(() => props.user?.email ?? '')

const resendSeconds = computed(() => {
  return Math.max(0, Math.ceil((resendAt.value - now.value) / 1000))
})

const codeExpired = computed(() => {
  return codeSent.value && expiresAt.value > 0 && now.value >= expiresAt.value
})

function showFeedback(message, type = 'info') {
  feedback.value = message
  feedbackType.value = type
}

function getErrorMessage(error, fallback) {
  return (error?.response?.data?.msg ||error?.response?.data?.message ||error?.message ||fallback)
}

function selectMethod(value) {
  if (requestingCode.value || updatingPassword.value || !methods.includes(value)) return
  feedback.value = ''
  return router.replace({
    query: { ...route.query, section: 'password', method: value },
  })
}

function toggleVisibility(field) {
  visible[field] = !visible[field]
}

function stopCountdown() {
  if (countdownTimer !== null) {
    window.clearInterval(countdownTimer)
    countdownTimer = null
  }
}

function startCountdown() {
  stopCountdown()

  countdownTimer = window.setInterval(() => {
    now.value = Date.now()
    if (expiresAt.value > 0 && now.value >= expiresAt.value) {
      stopCountdown()
    }
  }, 1000)
}

function clearCodeChallenge() {
  stopCountdown()
  challengeId.value = ''
  codeSent.value = false
  codeDigits.value = Array(CODE_LENGTH).fill('')
  resendAt.value = 0
  expiresAt.value = 0
}

async function sendCode() {
  if (requestingCode.value ||updatingPassword.value ||resendSeconds.value > 0) return
  feedback.value = ''
  if (!email.value) {
    showFeedback('Your account does not have an email address.', 'error')
    return
  }
  requestingCode.value = true
  try {
    const response = await requestPasswordChangeCodeApi()
    if (response?.code !== 1) throw new Error(response?.msg || 'Could not send the verification code.')
    const challenge = response.data
    if (!challenge?.challengeId) throw new Error('The server did not return a verification challenge.')

    const sentAt = Date.now()
    challengeId.value = challenge.challengeId
    codeSent.value = true
    codeDigits.value = Array(CODE_LENGTH).fill('')
    now.value = sentAt
    resendAt.value = sentAt + Number(challenge.resendAfterSeconds ?? 60) * 1000
    expiresAt.value = sentAt + Number(challenge.expiresInSeconds ?? 600) * 1000
    startCountdown()
    showFeedback('Verification code sent. Please check your email.', 'success')
    await nextTick()
    codeInputRefs[0]?.focus()
  } catch (error) {
    if (error?.response?.status !== 401) {
      showFeedback(getErrorMessage(error, 'Could not send the verification code.'),'error',)
    }
  } finally {
    requestingCode.value = false
  }
}

function fillCode(text, startIndex) {
  const digits = text.replace(/\D/g, '').slice(0, CODE_LENGTH - startIndex)
  if (!digits) return
  if (startIndex === 0) codeDigits.value = Array(CODE_LENGTH).fill('')

  for (let offset = 0; offset < digits.length; offset += 1) {
    codeDigits.value[startIndex + offset] = digits[offset]
  }

  nextTick(() => {
    const nextIndex = Math.min(startIndex + digits.length,CODE_LENGTH - 1,)
    codeInputRefs[nextIndex]?.focus()
  })
}

function onCodeInput(event, index) {
  const digits = event.target.value.replace(/\D/g, '')
  if (digits.length > 1 && event.inputType !== 'insertText') {
    event.target.value = ''
    fillCode(digits, index)
    return
  }
  const digit = digits.slice(-1)
  codeDigits.value[index] = digit
  event.target.value = digit
  if (digit && index < CODE_LENGTH - 1) {
    codeInputRefs[index + 1]?.focus()
  }
}

function onCodePaste(event, index) {
  const text = event.clipboardData?.getData('text') ?? ''
  const digits = text.replace(/\D/g, '')

  if (!digits) return

  event.preventDefault()
  fillCode(digits, index)
}

function onCodeKeydown(event, index) {
  if (event.key === 'Backspace' && !codeDigits.value[index] && index > 0) {
    codeDigits.value[index - 1] = ''
    codeInputRefs[index - 1]?.focus()
  } else if (event.key === 'ArrowLeft' && index > 0) {
    event.preventDefault()
    codeInputRefs[index - 1]?.focus()
  } else if (event.key === 'ArrowRight' && index < CODE_LENGTH - 1) {
    event.preventDefault()
    codeInputRefs[index + 1]?.focus()
  }
}

async function updatePassword() {
  if (requestingCode.value || updatingPassword.value) return
  feedback.value = ''
  if (method.value === 'password' && !form.currentPassword.trim()) {
    showFeedback('Please enter your current password.', 'error')
    return
  }
  if (method.value === 'email') {
    if (!codeSent.value || !challengeId.value) {
      showFeedback('Please send a verification code first.', 'error')
      return
    }

    if (codeExpired.value) {
      showFeedback('This code has expired. Please request a new code.','error',)
      return
    }

    if (codeDigits.value.join('').length !== CODE_LENGTH) {
      showFeedback('Please enter the 8-digit verification code.', 'error')
      return
    }
  }

  if (Array.from(form.newPassword).length < 12) {
    showFeedback('Your new password must contain at least 12 characters.','error',)
    return
  }

  if (!/[A-Z]/.test(form.newPassword) || !/[a-z]/.test(form.newPassword)) {
    showFeedback('Your new password must include uppercase and lowercase letters.','error',)
    return
  }

  if (new TextEncoder().encode(form.newPassword).length > 72) {
    showFeedback('Your new password is too long. Use at most 72 UTF-8 bytes.','error',)
    return
  }

  if (form.newPassword !== form.confirmPassword) {
    showFeedback('The new passwords do not match.', 'error')
    return
  }

  updatingPassword.value = true

  try {
    let response
    if (method.value === 'password') {
      response = await updatePasswordApi({currentPassword: form.currentPassword,newPassword: form.newPassword,})
    } else {
      response = await updatePasswordByEmailCodeApi({
        challengeId: challengeId.value,
        code: codeDigits.value.join(''),
        newPassword: form.newPassword,
      })
    }
    if (response?.code !== 1) throw new Error(response?.msg || 'Could not update your password.')
  
    form.currentPassword = ''
    form.newPassword = ''
    form.confirmPassword = ''
    clearCodeChallenge()
    showFeedback('Your password has been updated.', 'success')
  } catch (error) {
    if (error?.response?.status !== 401) {
      showFeedback( getErrorMessage(error, 'Could not update your password.'),'error',)
    }
  } finally {
    updatingPassword.value = false
  }
}

onBeforeUnmount(stopCountdown)
</script>

<template>
  <section
    class="section-panel password-panel"
    :class="{ 'password-panel--email': method === 'email' }"
    aria-labelledby="change-password-title"
  >
    <header class="panel-heading">
      <h2 id="change-password-title">Change Password</h2>
      <div class="panel-subtitle">
        For your security, we confirm your identity before changing your password.
        Choose whichever method suits you.
      </div>
    </header>

    <div
      class="method-switch"
      role="tablist"
      aria-label="Verification method"
    >
      <button
        type="button"
        role="tab"
        :aria-selected="method === 'password'"
        :class="{ active: method === 'password' }"
        :disabled="requestingCode || updatingPassword"
        @click="selectMethod('password')"
      >
        <el-icon><Key /></el-icon>
        <span>Current password</span>
      </button>

      <button
        type="button"
        role="tab"
        :aria-selected="method === 'email'"
        :class="{ active: method === 'email' }"
        :disabled="requestingCode || updatingPassword"
        @click="selectMethod('email')"
      >
        <el-icon><Message /></el-icon>
        <span>Email code</span>
      </button>
    </div>

    <form
      class="password-form"
      novalidate
      @submit.prevent="updatePassword"
    >
      <div class="password-fields">
        <Transition name="method-pop" mode="out-in">
          <div :key="method" class="method-content">
            <template v-if="method === 'password'">
              <div class="password-field">
                <label for="current-password">Current Password</label>

                <div class="input-wrap">
                  <input
                    id="current-password"
                    v-model="form.currentPassword"
                    :type="visible.currentPassword ? 'text' : 'password'"
                    autocomplete="current-password"
                    placeholder="Enter your current password"
                  >

                  <button
                    type="button"
                    class="visibility-button"
                    :aria-label="visible.currentPassword ? 'Hide current password' : 'Show current password'"
                    @click="toggleVisibility('currentPassword')"
                  >
                    <el-icon>
                      <Hide v-if="visible.currentPassword" />
                      <View v-else />
                    </el-icon>
                  </button>
                </div>

                <div class="method-help">
                  <span>Forgot your password?</span>
                  <button type="button" @click="selectMethod('email')">
                    Use an email code instead
                  </button>
                </div>
              </div>
            </template>

            <template v-else>
              <div class="password-field email-field">
                <label for="verification-email">Verification Email</label>

                <div class="input-wrap">
                  <input
                    id="verification-email"
                    :value="email"
                    type="email"
                    readonly
                  >
                  <el-icon class="email-icon"><Message /></el-icon>
                </div>

                <small>We'll send an 8-digit code to this address.</small>
              </div>

              <button
                type="button"
                class="send-code-button"
                :disabled="requestingCode || updatingPassword || resendSeconds > 0"
                @click="sendCode"
              >
                {{ requestingCode ? 'Sending...' : 'Send verification code' }}
              </button>

              <div class="method-help email-method-help">
                <span>Remember your password?</span>
                <button type="button" @click="selectMethod('password')">
                  Use your current password instead
                </button>
              </div>

              <div class="verification-field">
                <label>Verification Code</label>

                <div
                  class="code-inputs"
                  role="group"
                  aria-label="Eight-digit verification code"
                >
                  <input
                    v-for="(digit, index) in codeDigits"
                    :key="index"
                    :ref="element => { codeInputRefs[index] = element }"
                    :value="digit"
                    type="text"
                    inputmode="numeric"
                    pattern="[0-9]*"
                    maxlength="8"
                    :autocomplete="index === 0 ? 'one-time-code' : 'off'"
                    :aria-label="`Verification digit ${index + 1}`"
                    :disabled="!codeSent || updatingPassword"
                    @input="onCodeInput($event, index)"
                    @paste="onCodePaste($event, index)"
                    @keydown="onCodeKeydown($event, index)"
                  >
                </div>

                <div class="code-footer">
                  <span v-if="codeSent && resendSeconds > 0">
                    Resend code in
                    {{ Math.floor(resendSeconds / 60) }}:{{
                      String(resendSeconds % 60).padStart(2, '0')
                    }}
                  </span>

                  <button
                    v-else-if="codeSent"
                    type="button"
                    :disabled="requestingCode || updatingPassword"
                    @click="sendCode"
                  >
                    Resend code
                  </button>

                  <span v-else>Send a code to begin.</span>
                </div>
              </div>
            </template>
          </div>
        </Transition>

        <div class="password-field">
          <label for="new-password">New Password</label>

          <div class="input-wrap">
            <input
              id="new-password"
              v-model="form.newPassword"
              :type="visible.newPassword ? 'text' : 'password'"
              autocomplete="new-password"
              placeholder="At least 12 characters with uppercase and lowercase letters"
            >

            <button
              type="button"
              class="visibility-button"
              :aria-label="visible.newPassword ? 'Hide new password' : 'Show new password'"
              @click="toggleVisibility('newPassword')"
            >
              <el-icon>
                <Hide v-if="visible.newPassword" />
                <View v-else />
              </el-icon>
            </button>
          </div>
        </div>

        <div class="password-field">
          <label for="confirm-password">Confirm New Password</label>

          <div class="input-wrap">
            <input
              id="confirm-password"
              v-model="form.confirmPassword"
              :type="visible.confirmPassword ? 'text' : 'password'"
              autocomplete="new-password"
              placeholder="Re-enter your new password"
            >

            <button
              type="button"
              class="visibility-button"
              :aria-label="visible.confirmPassword ? 'Hide confirmation password' : 'Show confirmation password'"
              @click="toggleVisibility('confirmPassword')"
            >
              <el-icon>
                <Hide v-if="visible.confirmPassword" />
                <View v-else />
              </el-icon>
            </button>
          </div>
        </div>
      </div>

      <div class="submit-row">
        <div
          v-if="feedback"
          class="form-feedback"
          :class="`form-feedback--${feedbackType}`"
          :role="feedbackType === 'error' ? 'alert' : 'status'"
        >
          {{ feedback }}
        </div>

        <button
          type="submit"
          class="update-button"
          :disabled="requestingCode || updatingPassword"
        >
          {{ updatingPassword ? 'Updating...' : 'Update Password' }}
        </button>
      </div>
    </form>
  </section>
</template>

<style scoped>
.password-panel {
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  font-family: 'Inter', sans-serif;
}

.panel-heading h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
}

.panel-subtitle {
  margin-top: 3px;
  color: #7a6a54;
  font-size: 12px;
  line-height: 1.4;
}

.method-switch {
  display: grid;
  grid-template-columns: 1fr 1fr;
  width: min(570px, 100%);
  min-height: 46px;
  margin: 18px auto 17px;
  padding: 3px;
  border: 1px solid #e0d5c3;
  border-radius: 12px;
  background: #f2ede3;
}

.method-switch button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  min-width: 0;
  border: 1.5px solid transparent;
  border-radius: 9px;
  background: transparent;
  color: #7a6a54;
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}

.method-switch button.active {
  border-color: #b8922a;
  background: #fffdf9;
  color: #2b2620;
  font-weight: 700;
}

.method-switch .el-icon {
  color: #211e19;
  font-size: 18px;
}

.method-switch button.active .el-icon {
  animation: method-icon-wiggle 380ms ease;
}

@keyframes method-icon-wiggle {
  0% {
    transform: rotate(-10deg) scale(0.9);
  }

  55% {
    transform: rotate(8deg) scale(1.12);
  }

  100% {
    transform: rotate(0) scale(1);
  }
}

.password-form {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 0;
}

.method-pop-enter-active {
  transition:
    opacity 280ms ease,
    transform 320ms cubic-bezier(0.2, 1.3, 0.4, 1);
}

.method-pop-leave-active {
  transition:
    opacity 140ms ease,
    transform 140ms ease;
}

.method-pop-enter-from {
  opacity: 0;
  transform: translateY(10px) scale(0.98);
}

.method-pop-leave-to {
  opacity: 0;
  transform: translateY(-5px) scale(0.99);
}

.password-field {
  margin-bottom: 14px;
}

.password-field label,
.verification-field label {
  display: block;
  margin-top: 3px;
  margin-bottom: 7px;
  color: #7a6a54;
  font-size: 13px;
  font-weight: 700;
}

.input-wrap {
  position: relative;
}

.input-wrap input {
  box-sizing: border-box;
  display: block;
  width: 100%;
  height: 44px;
  padding: 0 48px 0 14px;
  border: 1.5px solid #e0d5c3;
  border-radius: 10px;
  outline: none;
  background: #fff;
  color: #2b2620;
  font: inherit;
  font-size: 14px;
}

.input-wrap input::placeholder {
  color: #b8a996;
}

.input-wrap input:focus,
.code-inputs input:focus {
  border-color: #b8922a;
  box-shadow: 0 0 0 3px rgb(184 146 42 / 14%);
}

.input-wrap input[readonly] {
  background: #f2ede3;
  color: #8d8170;
}

.visibility-button,
.email-icon {
  position: absolute;
  top: 50%;
  right: 13px;
  transform: translateY(-50%);
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  color: #211e19;
  font-size: 19px;
}

.visibility-button {
  padding: 0;
  border: 0;
  background: transparent;
  cursor: pointer;
}

.email-icon {
  pointer-events: none;
}

.method-help {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 5px 14px;
  margin: 5px 0 0 5px;
  color: #7a6a54;
  font-size: 11.5px;
}

.method-help button,
.code-footer button {
  padding: 0;
  border: 0;
  background: transparent;
  color: #b8922a;
  font: inherit;
  font-weight: 700;
  cursor: pointer;
}

.email-field {
  margin-bottom: 8px;
}

.email-field small,
.demo-code {
  display: block;
  margin: 5px 0 0 5px;
  color: #7a6a54;
  font-size: 11.5px;
}

.send-code-button {
  display: flex;
  justify-content: center;
  align-items: center;
  align-self:center;
  width: min(570px, 100%);
  min-height: 44px;
  margin: 15px auto 0;
  border: 0;
  border-radius: 10px;
  background: #b8922a;
  color: #fff;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.send-code-button:disabled,
.update-button:disabled {
  opacity: 0.72;
  cursor: default;
}

.email-method-help {
  margin-top: 8px;
  margin-bottom: 12px;
}

.verification-field {
  margin-bottom: 12px;
}

.code-inputs {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 12px;
  width: min(520px, 100%);
  margin: 0 auto;
}

.code-inputs input {
  box-sizing: border-box;
  width: 100%;
  height: 69px;
  padding: 0;
  border: 1.5px solid #e0d5c3;
  border-radius: 10px;
  outline: none;
  background: #fff;
  color: #7a6a54;
  font-weight: 700;
  font: inherit;
  font-size: 20px;
  text-align: center;
}

.code-inputs input:disabled {
  background: #faf8f4;
}

.code-footer {
  width: min(520px, 100%);
  min-height: 18px;
  margin: 8px auto 0;
  color: #7a6a54;
  font-size: 11.5px;
}

.demo-code {
  width: min(450px, 100%);
  margin-right: auto;
  margin-left: auto;
}

.demo-code strong {
  color: #b8922a;
}

.submit-row {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  margin-top: auto;
  padding-top: 16px;
  padding-bottom: 6px;
}

.form-feedback {
  flex: 1;
  font-size: 12px;
  line-height: 1.35;
}

.form-feedback--error {
  color: #c43b2c;
}

.form-feedback--success {
  color: #397548;
}

.update-button {
  flex-shrink: 0;
  min-height: 42px;
  padding: 0 16px;
  border: 0;
  border-radius: 10px;
  background: #b8922a;
  color: #fff;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.password-panel button:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 2px;
}

@media (max-width: 600px) {
  .method-switch button {
    font-size: 11px;
  }

  .method-switch .el-icon {
    font-size: 15px;
  }

  .code-inputs {
    gap: 4px;
  }

  .code-inputs input {
    height: 40px;
    font-size: 17px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .method-pop-enter-active,
  .method-pop-leave-active {
    transition: none;
  }

  .method-switch button.active .el-icon {
    animation: none;
  }
}

.password-fields {
  display: contents;
}

.password-panel--email {
  overflow: hidden;
}

.password-panel--email .panel-heading,
.password-panel--email .method-switch,
.password-panel--email .submit-row {
  flex-shrink: 0;
}

.password-panel--email .password-fields {
  display: flex;
  flex-direction: column;
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
}

.password-panel--email .password-fields > * {
  flex-shrink: 0;
}

</style>