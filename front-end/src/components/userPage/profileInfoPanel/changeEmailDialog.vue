<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { requestEmailChangeApi, updateEmailApi } from '@/api/user'

const props = defineProps({
  open: {
    type: Boolean,
    default: false,
  },
  currentEmail: {
    type: String,
    default: '',
  },
})

const emit = defineEmits(['close', 'updated'])

const step = ref(1)
const currentPassword = ref('')
const newEmail = ref('')
const passwordVisible = ref(false)

const pendingEmail = ref('')
const challengePassword = ref('')
const challengeId = ref('')
const codeDigits = ref(Array(8).fill(''))

const passwordError = ref('')
const emailError = ref('')
const formError = ref('')
const codeError = ref('')
const resendError = ref('')

const attemptsExhausted = ref(false)
const serverCodeExpired = ref(false)

const requesting = ref(false)
const verifying = ref(false)

const now = ref(Date.now())
const resendAt = ref(0)
const expiresAt = ref(0)

const dialogRef = ref(null)
const passwordInput = ref(null)
const newEmailInput = ref(null)
const codeInputRefs = []

let timerId = null

const resendRemaining = computed(() => {
  return Math.max(0, Math.ceil((resendAt.value - now.value) / 1000))
})

const codeExpired = computed(() => {
  return (serverCodeExpired.value || (expiresAt.value > 0 && now.value >= expiresAt.value))
})

watch(codeExpired, (expired) => {
  if (expired && step.value === 2 && !attemptsExhausted.value) {
    codeError.value = 'This code has expired. Please request a new code.'
  }
})

const codeComplete = computed(() => {
  return codeDigits.value.join('').length === 8
})

const resendTime = computed(() => {
  const minutes = Math.floor(resendRemaining.value / 60)
  const seconds = String(resendRemaining.value % 60).padStart(2, '0')
  return `${minutes}:${seconds}`
})

function stopTimer() {
  if (timerId !== null) {
    window.clearInterval(timerId)
    timerId = null
  }
}

function startTimer() {
  stopTimer()
  now.value = Date.now()

  timerId = window.setInterval(() => {
    now.value = Date.now()
  }, 1000)
}

function resetDialog() {
    step.value = 1
    currentPassword.value = ''
    newEmail.value = ''
    passwordVisible.value = false
    pendingEmail.value = ''
    challengePassword.value = ''
    challengeId.value = ''
    codeDigits.value = Array(8).fill('')
    resendAt.value = 0
    expiresAt.value = 0
    passwordError.value = ''
    emailError.value = ''
    formError.value = ''
    codeError.value = ''
    resendError.value = ''
    attemptsExhausted.value = false
    serverCodeExpired.value = false
}

watch(
  () => props.open,
  async (open) => {
    if (open) {
      resetDialog()
      startTimer()
      await nextTick()
      passwordInput.value?.focus()
    } else {
      stopTimer()
      resetDialog()
    }
  },
  { immediate: true },
)

onBeforeUnmount(stopTimer)

function closeDialog() {
  if (requesting.value || verifying.value) return
  emit('close')
}

function keepFocusInDialog(event) {
  if (event.key !== 'Tab' || !dialogRef.value) return

  const focusable = Array.from(
    dialogRef.value.querySelectorAll(
      'button:not([disabled]), input:not([disabled])',
    ),
  ).filter((element) => element.getClientRects().length > 0)

  if (focusable.length === 0) return

  const first = focusable[0]
  const last = focusable[focusable.length - 1]

  if (event.shiftKey && document.activeElement === first) {
    event.preventDefault()
    last.focus()
  } else if (!event.shiftKey && document.activeElement === last) {
    event.preventDefault()
    first.focus()
  }
}

function applyChallenge(data, email) {
    if (!data?.challengeId) {
        throw new Error('The verification request did not return a challenge ID.')
    }

    const sentAt = Date.now()

    challengeId.value = data.challengeId
    pendingEmail.value = email
    challengePassword.value = currentPassword.value
    codeDigits.value = Array(8).fill('')
    resendAt.value = sentAt + Number(data.resendAfterSeconds ?? 60) * 1000
    expiresAt.value = sentAt + Number(data.expiresInSeconds ?? 600) * 1000
    now.value = sentAt
    step.value = 2
    passwordError.value = ''
    emailError.value = ''
    formError.value = ''
    codeError.value = ''
    resendError.value = ''
    attemptsExhausted.value = false
    serverCodeExpired.value = false
}

function getErrorMessage(error, fallback) {
  return (error?.response?.data?.msg ||error?.response?.data?.message ||error?.message ||fallback)
}

function handleRequestError(error, isResend = false) {
  const status = error?.response?.status
  const message = getErrorMessage(error, 'Could not send the verification code.')
  if (status === 401) return
  if (status === 403 && /current password is incorrect/i.test(message)) {
    step.value = 1
    passwordError.value = 'Current password is incorrect.'
    nextTick(() => passwordInput.value?.focus())
    return
  }
  if (status === 409 && /email already exists/i.test(message)) {
    step.value = 1
    emailError.value = 'This email is already in use.'
    nextTick(() => newEmailInput.value?.focus())
    return
  }
  if (status === 429) {
    const text = 'Please wait before requesting another code.'

    if (isResend) {
      resendError.value = text
    } else {
      emailError.value = text
    }
    return
  }

  if (isResend) {
    resendError.value = message
  } else {
    formError.value = message
  }
}

async function sendCode() {
  if (requesting.value || verifying.value) return
  passwordError.value = ''
  emailError.value = ''
  formError.value = ''
  const email = newEmail.value.trim().toLowerCase()
  if (!currentPassword.value.trim()) {
    passwordError.value = 'Please enter your current password.'
    passwordInput.value?.focus()
    return
  }
  if (email.length > 100 ||!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    emailError.value = 'Please enter a valid email address.'
    newEmailInput.value?.focus()
    return
  }
  if (email === props.currentEmail.trim().toLowerCase()) {
    emailError.value = 'Please choose a different email address.'
    newEmailInput.value?.focus()
    return
  }
  if (challengeId.value &&email === pendingEmail.value &&currentPassword.value === challengePassword.value &&!codeExpired.value) {
    step.value = 2
    await nextTick()
    codeInputRefs[0]?.focus()
    return
  }

  requesting.value = true

  try {
    const response = await requestEmailChangeApi({
      currentPassword: currentPassword.value,
      newEmail: email,
    })
    if (response?.code !== 1) 
      throw new Error(response?.msg || 'Could not send the verification code.')

    applyChallenge(response.data, email)
    await nextTick()
    codeInputRefs[0]?.focus()
  } catch (error) {
    console.error('Requesting email change failed:', error)
    handleRequestError(error)
  } finally {
    requesting.value = false
  }
}


async function goBack() {
  if (requesting.value || verifying.value) return

  step.value = 1
  await nextTick()
  passwordInput.value?.focus()
}

function fillCode(digits, startIndex) {
  if (!attemptsExhausted.value && !codeExpired.value) codeError.value = ''
  const values = digits.replace(/\D/g, '').slice(0, 8 - startIndex)

  for (let offset = 0; offset < values.length; offset += 1) {
    codeDigits.value[startIndex + offset] = values[offset]
  }

  nextTick(() => {
    const nextIndex = Math.min(startIndex + values.length, 7)
    codeInputRefs[nextIndex]?.focus()
  })
}

function onCodeInput(event, index) {
  if (!attemptsExhausted.value && !codeExpired.value) codeError.value = ''
  const digits = event.target.value.replace(/\D/g, '')

  if (digits.length > 1) {
    event.target.value = ''
    fillCode(digits, index)
    return
  }

  codeDigits.value[index] = digits
  event.target.value = digits

  if (digits && index < 7) {
    codeInputRefs[index + 1]?.focus()
  }
}

function onCodePaste(event, index) {
  const digits = event.clipboardData?.getData('text').replace(/\D/g, '') ?? ''

  if (!digits) return

  event.preventDefault()
  fillCode(digits, index)
}

function onCodeKeydown(event, index) {
  if (event.key === 'Backspace' && !codeDigits.value[index] && index > 0) {
    codeInputRefs[index - 1]?.focus()
  } else if (event.key === 'ArrowLeft' && index > 0) {
    event.preventDefault()
    codeInputRefs[index - 1]?.focus()
  } else if (event.key === 'ArrowRight' && index < 7) {
    event.preventDefault()
    codeInputRefs[index + 1]?.focus()
  }
}

async function resendCode() {
  if (requesting.value ||verifying.value ||resendRemaining.value > 0 ||!challengeId.value) return
  resendError.value = ''
  requesting.value = true
  try {
    const response = await requestEmailChangeApi({
      currentPassword: challengePassword.value,
      newEmail: pendingEmail.value,
    })
    if (response?.code !== 1) throw new Error(response?.msg || 'Could not resend the code.')

    applyChallenge(response.data, pendingEmail.value)
    ElMessage.success('A new code was sent.')
    await nextTick()
    codeInputRefs[0]?.focus()
  } catch (error) {
    console.error('Resending email code failed:', error)
    handleRequestError(error, true)
  } finally {
    requesting.value = false
  }
}

async function verifyCode() {
  if (verifying.value || requesting.value) return
  const code = codeDigits.value.join('')
  if (!/^\d{8}$/.test(code)) {
    codeError.value = 'Please enter the 8-digit code.'
    return
  }
  if (codeExpired.value) {
    codeError.value = 'This code has expired. Please request a new code.'
    return
  }
  if (attemptsExhausted.value) {
    codeError.value = 'No attempts left. Please request a new code.'
    return
  }
  codeError.value = ''
  verifying.value = true
  let updated = false
  try {
    const response = await updateEmailApi({
      challengeId: challengeId.value,
      code,
    })
    if (response?.code !== 1) throw new Error(response?.msg || 'Could not verify the code.')
    updated = true
  } catch (error) {
    console.error('Updating email failed:', error)
    const status = error?.response?.status
    const message = getErrorMessage(error, 'Could not verify the code.')
    if (status === 400 && /incorrect verification code/i.test(message)) {
      const match = message.match(/(\d+)\s+attempts?\s+left/i)
      const remaining = match ? Number(match[1]) : null
      if (remaining === 0) {
        attemptsExhausted.value = true
        codeError.value =
          "That code isn't right. You have no attempts left. Please resend the code."
      } else if (remaining !== null) {
        codeError.value =
          `That code isn't right. You have ${remaining} ` +
          `attempt${remaining === 1 ? '' : 's'} left.`
      } else {
        codeError.value = "That code isn't right. Please try again."
      }
    } else if (status === 410 || /code expired/i.test(message)) {
      serverCodeExpired.value = true
      codeError.value = 'This code has expired. Please request a new code.'
    } else if (status === 429 && /too many attempts/i.test(message)) {
      attemptsExhausted.value = true
      codeError.value = 'No attempts left. Please request a new code.'
    } else if (status === 409 && /email already exists/i.test(message)) {
      step.value = 1
      emailError.value = 'This email is already in use.'
      await nextTick()
      newEmailInput.value?.focus()
    } else if (status === 400 && /invalid or used challenge/i.test(message)) {
      serverCodeExpired.value = true
      codeError.value = 'This verification request is no longer valid. Please request a new code.'
    } else if (status !== 401) {
      codeError.value = message
    }
  } finally {
    verifying.value = false
  }
  if (updated) {
    emit('updated', pendingEmail.value)
  }
}
</script>

<template>
  <Teleport to="body">
    <div
      v-if="open"
      class="email-modal-overlay"
      @click.self="closeDialog"
    >
      <section
        ref="dialogRef"
        class="email-modal-card"
        :class="{ 'email-modal-card--verify': step === 2 }"
        role="dialog"
        aria-modal="true"
        :aria-labelledby="step === 1 ? 'email-step-one-title' : 'email-step-two-title'"
        @keydown="keepFocusInDialog"
        @keydown.esc.stop.prevent="closeDialog"
      >
        <button
          type="button"
          class="email-modal-close"
          aria-label="Close"
          :disabled="requesting || verifying"
          @click="closeDialog"
        >
          <el-icon><Close /></el-icon>
        </button>

        <template v-if="step === 1">
          <p class="email-step-label">STEP 1 OF 2</p>
          <h2 id="email-step-one-title">Change email</h2>

          <p class="email-modal-description">
            Confirm your password and verify your new <br> email address to keep your account safe.
          </p>

          <form novalidate @submit.prevent="sendCode">
            <div class="email-modal-field">
              <label for="current-email-password">Current password</label>

              <div class="password-input-wrap">
                <input
                    id="current-email-password"
                    ref="passwordInput"
                    v-model="currentPassword"
                    :type="passwordVisible ? 'text' : 'password'"
                    autocomplete="current-password"
                    placeholder="Enter your current password"
                    required
                    :disabled="requesting"
                    :class="{ 'has-error': Boolean(passwordError) }"
                    :aria-invalid="Boolean(passwordError)"
                    aria-describedby="email-password-error"
                    @input="passwordError = ''; formError = ''"
                >

                <button
                  type="button"
                  class="password-visibility-button"
                  :aria-label="passwordVisible ? 'Hide password' : 'Show password'"
                  :disabled="requesting"
                  @click="passwordVisible = !passwordVisible"
                >
                  <el-icon>
                    <Hide v-if="passwordVisible" />
                    <View v-else />
                  </el-icon>
                </button>
              </div>
              <p
                v-if="passwordError"
                id="email-password-error"
                class="email-field-error"
                role="alert"
              >
              {{ passwordError }}
              </p>
            </div>

            <div class="email-modal-field">
              <label for="new-email-address">New email</label>
              <input
                id="new-email-address"
                v-model="newEmail"
                type="email"
                autocomplete="email"
                maxlength="100"
                placeholder="name@example.com"
                required
                :disabled="requesting"
                ref="newEmailInput"
                :class="{ 'has-error': Boolean(emailError) }"
                :aria-invalid="Boolean(emailError)"
                aria-describedby="new-email-error"
                @input="emailError = ''; formError = ''"
              >
                <small>We'll send an 8-digit code to this address.</small>
                <p
                v-if="emailError"
                id="new-email-error"
                class="email-field-error"
                role="alert"
                >
                {{ emailError }}
                </p>

                <p v-if="formError" class="email-field-error" role="alert">
                {{ formError }}
                </p>
            </div>

            <div class="email-modal-actions">
              <button
                type="button"
                class="email-cancel-button"
                :disabled="requesting"
                @click="closeDialog"
              >
                Cancel
              </button>

              <button
                type="submit"
                class="email-primary-button"
                :disabled="requesting"
              >
                {{ requesting ? 'Sending...' : 'Send code' }}
              </button>
            </div>
          </form>
        </template>

        <template v-else>
          <button
            type="button"
            class="email-back-button"
            :disabled="requesting || verifying"
            @click="goBack"
          >
            <el-icon><ArrowLeft /></el-icon>
            Back
          </button>

          <h2 id="email-step-two-title">Verify your new email</h2>

          <p class="email-modal-description">
            We sent an 8-digit code to<br>
            <strong>{{ pendingEmail }}</strong>
          </p>

          <form @submit.prevent="verifyCode">
            <label class="verification-label">
              VERIFICATION CODE
            </label>

            <div
            class="verification-inputs"
            :class="{ 'has-error': Boolean(codeError) }"
            role="group"
            aria-label="Verification code"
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
                :aria-label="`Code digit ${index + 1}`"
                :disabled="requesting || verifying"
                @input="onCodeInput($event, index)"
                @paste="onCodePaste($event, index)"
                @keydown="onCodeKeydown($event, index)"
                :aria-invalid="Boolean(codeError)"
                aria-describedby="email-code-error"
              >
            </div>
            <p
            v-if="codeError"
            id="email-code-error"
            class="code-error"
            role="alert"
            >
            {{ codeError }}
            </p>
            <div class="resend-row">
              <button
                type="button"
                class="resend-button"
                :disabled="resendRemaining > 0 || requesting || verifying"
                @click="resendCode"
              >
                {{
                  requesting
                    ? 'Sending...'
                    : resendRemaining > 0
                      ? `Resend code in ${resendTime}`
                      : 'Resend code'
                }}
              </button>
            </div>
            <p v-if="resendError" class="resend-error" role="alert">
            {{ resendError }}
            </p>

            <div class="email-modal-actions">
              <button
                type="button"
                class="email-cancel-button"
                :disabled="requesting || verifying"
                @click="closeDialog"
              >
                Cancel
              </button>

              <button
                type="submit"
                class="email-primary-button"
                :disabled="!codeComplete || codeExpired || attemptsExhausted || requesting || verifying"
              >
                {{ verifying ? 'Verifying...' : 'Verify & update' }}
              </button>
            </div>
          </form>
        </template>
      </section>
    </div>
  </Teleport>
</template>

<style scoped>
.email-modal-overlay {
  position: fixed;
  z-index: 10001;
  inset: 0;
  display: grid;
  place-items: center;
  padding: 16px;
  background: rgb(43 35 27 / 22%);
}

.email-modal-card {
  box-sizing: border-box;
  position: relative;
  width: min(500px, 100%);
  height: 403px;
  overflow-y: auto;
  padding: 30px 35px ;
  border: 1.5px solid #e0d5c3;
  border-radius: 20px;
  background: #fffdf8;
  color: #2b2620;
  box-shadow: 0 18px 45px rgb(43 35 27 / 12%);
  font-family: 'Inter', sans-serif;
}

.email-modal-card--verify {
  width: min(500px, 100%);
  height: 335px;
  padding: 30px 44px;
}

.email-modal-close {
  position: absolute;
  top: 16px;
  right: 16px;
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #d3c4ad;
  font-size: 20px;
  cursor: pointer;
}

.email-modal-close:hover {
  color: #7a6a54;
}

.email-step-label {
  margin: 0 0 4px;
  color: #b8922a;
  font-size: 11px;
  font-weight: 700;
}

.email-modal-card h2 {
  margin: 0;
  color: #2b2620;
  font-size: 22px;
  line-height: 1.25;
}

.email-modal-description {
  margin: 8px 0 15px;
  color: #7a6a54;
  font-size: 12px;
  line-height: 1.35;
}

.email-modal-description strong {
  color: #2b2620;
}

.email-modal-field {
  margin-bottom: 12px;
}

.email-modal-field label,
.verification-label {
  display: block;
  margin-bottom: 7px;
  color: #7a6a54;
  font-size: 12px;
  font-weight: 700;
}

.verification-label {
    padding-top: 4px;
}

.email-modal-field input {
  box-sizing: border-box;
  width: 100%;
  height: 44px;
  padding: 0 16px;
  border: 1.5px solid #e0d5c3;
  border-radius: 11px;
  outline: none;
  background: #fff;
  color: #2b2620;
  font: inherit;
  font-size: 14.5px;
}

.email-modal-field input::placeholder {
  color: #b8a996;
}

.email-modal-field input:focus,
.verification-inputs input:focus {
  border-color: #b8922a;
  box-shadow: 0 0 0 3px rgb(184 146 42 / 16%);
}

.email-modal-field small {
  display: block;
  margin-top: 6px;
  color: #7a6a54;
  font-size: 11.5px;
}

.password-input-wrap {
  position: relative;
}

.password-input-wrap input {
  padding-right: 52px;
}

.password-visibility-button {
  position: absolute;
  top: 50%;
  right: 10px;
  transform: translateY(-50%);
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border: 0;
  background: transparent;
  color: #211e19;
  font-size: 20px;
  cursor: pointer;
}

.email-modal-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-top: 27px;
}

.email-modal-actions button {
  min-height: 46px;
  padding: 8px 12px;
  border-radius: 14px;
  font: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
}

.email-cancel-button {
  border: 1.5px solid #e0d5c3;
  background: #fffdf8;
  color: #2b2620;
}

.email-primary-button {
  border: 1.5px solid #b8922a;
  background: #b8922a;
  color: #fff;
}

.email-primary-button:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.email-back-button {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  margin: 0 0 6px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #7a6a54;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.verification-inputs {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 4px;
}

.verification-inputs input {
  box-sizing: border-box;
  width: 40px;
  min-width: 0;
  height: 51px;
  padding: 0;
  border: 1.5px solid #e0d5c3;
  border-radius: 10px;
  outline: none;
  background: #fff;
  color: #7a6a54;
  font: inherit;
  font-size: 23px;
  text-align: center;
}

.resend-row {
  margin-top: 20px;
  text-align: center;
}

.resend-button {
  padding: 3px 6px 0px;
  border: 0;
  background: transparent;
  color: #b8922a;
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}

.resend-button:disabled {
  color: #7a6a54;
  cursor: default;
}

.email-modal-card button:focus-visible {
  outline: 2px solid #b8922a;
  outline-offset: 3px;
}

@media (max-width: 600px) {
  .email-modal-card,
  .email-modal-card--verify {
    padding: 36px 20px 24px;
  }

  .verification-inputs {
    gap: 4px;
  }

  .verification-inputs input {
    height: 48px;
    font-size: 19px;
  }
}

.email-modal-card {
  height: auto;
  min-height: 403px;
  max-height: calc(100dvh - 32px);
}

.email-modal-card--verify {
  height: auto;
  min-height: 335px;
}

.email-modal-field input.has-error,
.email-modal-field input.has-error:focus,
.verification-inputs.has-error input,
.verification-inputs.has-error input:focus {
  border-color: #d43d2c;
  background: #fff7f5;
  box-shadow: none;
}

.email-field-error,
.code-error,
.resend-error {
  margin: 5px 0 0;
  color: #d43d2c;
  font-size: 12px;
  line-height: 1.35;
}

.code-error,
.resend-error {
  text-align: left;
}
</style>