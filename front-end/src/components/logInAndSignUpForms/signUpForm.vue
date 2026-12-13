<script setup>
import {computed, nextTick, onBeforeUnmount, onMounted, ref, watch,} from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { requestSignupApi, verifySignupApi,} from '@/api/user'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'

const router = useRouter()
const logInAndSignUpStore = useLogInAndSignUpStore()

const username = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const verificationCode = ref(Array(8).fill(''))
const agreeToTerms = ref(false)
const receiveUpdates = ref(true)

const challengeId = ref('')
const expiresAt = ref(0)
const resendAt = ref(0)
const now = ref(Date.now())

const requestingCode = ref(false)
const verifyingSignup = ref(false)
const formMessage = ref('')
const messageIsError = ref(false)

const codeInputs = []
let clockTimer

const resendRemaining = computed(() =>
  Math.max(0, Math.ceil((resendAt.value - now.value) / 1000))
)

const codeExpired = computed(() =>
  Boolean(challengeId.value && expiresAt.value && now.value >= expiresAt.value)
)

const resendTime = computed(() => {
  const minutes = Math.floor(resendRemaining.value / 60)
  const seconds = String(resendRemaining.value % 60).padStart(2, '0')
  return `${minutes}:${seconds}`
})

onMounted(() => {
  clockTimer = window.setInterval(() => {now.value = Date.now()}, 1000)
})

onBeforeUnmount(() => {
  window.clearInterval(clockTimer)
})

function clearMessage() {
  formMessage.value = ''
  messageIsError.value = false
}

function showError(message) {
  formMessage.value = message
  messageIsError.value = true
}

function getRequestError(error, fallback) {
  return (error?.response?.data?.detail || error?.response?.data?.msg || error?.message || fallback)
}

function resetChallenge() {
  challengeId.value = ''
  expiresAt.value = 0
  verificationCode.value = Array(8).fill('')
  clearMessage()
}

watch([username, email, password], (newValues, oldValues) => {
  if (!challengeId.value) return
  const emailChanged = newValues[1] !== oldValues[1]
  resetChallenge()
  if (emailChanged) {
    resendAt.value = 0
  }
})

function validateAccountDetails() {
  if (!username.value.trim() || !email.value.trim()) {
    showError('Please enter your username and email address.')
    return false
  }

  if (username.value.trim().length > 20) {
    showError('Username must be 20 characters or fewer.')
    return false
  }

  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value.trim())) {
    showError('Please enter a valid email address.')
    return false
  }

  if (password.value.length < 12 ||!/[a-z]/.test(password.value) ||!/[A-Z]/.test(password.value)) {
    showError('Password must have at least 12 characters, including uppercase and lowercase letters.' )
    return false
  }

  if (password.value !== confirmPassword.value) {
    showError('The passwords do not match.')
    return false
  }

  if (!agreeToTerms.value) {
    showError('Please agree to the Terms of Service and Privacy Policy.')
    return false
  }

  return true
}

async function sendVerificationCode() {
  if (
    requestingCode.value ||
    verifyingSignup.value ||
    resendRemaining.value > 0
  ) {
    return
  }

  clearMessage()
  if (!validateAccountDetails()) return

  const payload = {
    username: username.value.trim(),
    email: email.value.trim().toLowerCase(),
    password: password.value,
  }

  requestingCode.value = true

  try {
    const response = await requestSignupApi(payload)
    if (response?.code !== 1 || !response.data?.challengeId) {
      throw new Error(response?.msg || 'Could not send the verification code.')
    }

    const sentAt = Date.now()
    now.value = sentAt
    resendAt.value = sentAt + Number(response.data.resendAfterSeconds ?? 60) * 1000

    if (username.value.trim() !== payload.username || email.value.trim().toLowerCase() !== payload.email || password.value !== payload.password) {
      showError('Account details changed. Please request a new code.')
      return
    }

    challengeId.value = response.data.challengeId
    expiresAt.value = sentAt + Number(response.data.expiresInSeconds ?? 600) * 1000
    verificationCode.value = Array(8).fill('')

    formMessage.value = `Verification code sent to ${payload.email}.`
    messageIsError.value = false

    await nextTick()
    codeInputs[0]?.focus()
  } catch (error) {
    showError(getRequestError(error, 'Could not send the verification code.'))
  } finally {
    requestingCode.value = false
  }
}

function setCodeInput(element, index) {
  codeInputs[index] = element
}

function onCodeInput(event, index) {
  const digit = event.target.value.replace(/\D/g, '').slice(-1)
  verificationCode.value[index] = digit
  event.target.value = digit
  clearMessage()

  if (digit && index < 7) {
    codeInputs[index + 1]?.focus()
  }
}

function onCodeKeydown(event, index) {
  if (event.key === 'Backspace' &&!verificationCode.value[index] && index > 0 ) {
    codeInputs[index - 1]?.focus()
  }

  if (event.key === 'ArrowLeft' && index > 0) {
    event.preventDefault()
    codeInputs[index - 1]?.focus()
  }

  if (event.key === 'ArrowRight' && index < 7) {
    event.preventDefault()
    codeInputs[index + 1]?.focus()
  }
}

function onCodePaste(event, startIndex) {
  const pastedDigits = event.clipboardData
    ?.getData('text')
    .replace(/\D/g, '')
    .slice(0, 8 - startIndex)

  if (!pastedDigits) return

  event.preventDefault()
  clearMessage()

  for (let offset = 0; offset < pastedDigits.length; offset += 1) {
    const index = startIndex + offset
    verificationCode.value[index] = pastedDigits[offset]

    if (codeInputs[index]) {
      codeInputs[index].value = pastedDigits[offset]
    }
  }

  codeInputs[Math.min(startIndex + pastedDigits.length, 7)]?.focus()
}

async function handleSubmit() {
  if (requestingCode.value || verifyingSignup.value) return

  clearMessage()
  if (!validateAccountDetails()) return

  if (!challengeId.value) {
    showError('Please send a verification code first.')
    return
  }

  if (codeExpired.value) {
    showError('The code has expired. Please request a new code.')
    return
  }

  const code = verificationCode.value.join('')

  if (!/^\d{8}$/.test(code)) {
    showError('Please enter the 8-digit verification code.')
    return
  }

  verifyingSignup.value = true

  try {
    const response = await verifySignupApi({challengeId: challengeId.value, code, })

    if (response?.code !== 1 || !response.data?.token) {
      throw new Error(response?.msg || 'Could not create your account.')
    }

    logInAndSignUpStore.logInSuccess(response.data)
    ElMessage.success('Account created successfully')
    await router.push('/home')
  } catch (error) {
    showError(
      getRequestError(error, 'Could not verify the code. Please try again.')
    )
  } finally {
    verifyingSignup.value = false
  }
}
</script>

<template>
  <form class="form" @submit.prevent="handleSubmit">
    <div class="formTitle">
      <h1>Create Your Account</h1>
      <p>Start your journey through architectural history</p>
    </div>

    <div class="formColumn">
      <label class="formColumnTitle" for="signup-username">USERNAME</label>
      <input
        id="signup-username"
        v-model="username"
        type="text"
        placeholder="username"
        autocomplete="username"
        @input="formMessage = ''"
      >
    </div>

    <div class="formColumn">
      <label class="formColumnTitle" for="signup-email">EMAIL ADDRESS</label>
      <input
        id="signup-email"
        v-model="email"
        type="email"
        placeholder="you@example.com"
        autocomplete="email"
        @input="formMessage = ''"
      >
    </div>

    <div class="formColumn">
      <label class="formColumnTitle" for="signup-password">PASSWORD</label>
      <input
        id="signup-password"
        v-model="password"
        type="password"
        placeholder="At least 12 characters with uppercase and lowercase letters"
        autocomplete="new-password"
        @input="formMessage = ''"
      >
    </div>

    <div class="formColumn">
      <label class="formColumnTitle" for="signup-confirm-password">
        CONFIRM PASSWORD
      </label>
      <input
        id="signup-confirm-password"
        v-model="confirmPassword"
        type="password"
        placeholder="Repeat your password"
        autocomplete="new-password"
        @input="formMessage = ''"
      >
    </div>

    <div class="formColumn codeColumn">
        <div class="codeHeader">
            <label class="formColumnTitle" for="signup-code-1">
            VERIFICATION CODE
            </label>

            <button
            class="sendCodeButton"
            type="button"
            :disabled="requestingCode || verifyingSignup || resendRemaining > 0"
            @click="sendVerificationCode"
            >
            {{
                requestingCode
                ? 'Sending...'
                : resendRemaining > 0
                    ? `Resend in ${resendTime}`
                    : challengeId
                    ? 'Resend code'
                    : 'Send code'
            }}
            </button>
        </div>

        <div class="verificationInputs">
                <input
                v-for="number in 8"
                :id="`signup-code-${number}`"
                :key="number"
                :ref="element => setCodeInput(element, number - 1)"
                :value="verificationCode[number - 1]"
                :aria-label="`Verification code digit ${number}`"
                type="text"
                inputmode="numeric"
                pattern="[0-9]*"
                maxlength="1"
                :autocomplete="number === 1 ? 'one-time-code' : 'off'"
                :disabled="verifyingSignup"
                @input="onCodeInput($event, number - 1)"
                @keydown="onCodeKeydown($event, number - 1)"
                @paste="onCodePaste($event, number - 1)"
                >
            </div>
    </div>

    <div class="options">
      <div class="optionRow">
        <input
          id="signup-agreement"
          v-model="agreeToTerms"
          type="checkbox"
          @change="formMessage = ''"
        >
        <label for="signup-agreement">
          I agree to the
        </label>
        <RouterLink to="/terms" target="_blank" rel="noopener noreferrer">Terms of Service</RouterLink>
        <span>and</span>
        <RouterLink to="/privacy" target="_blank" rel="noopener noreferrer">Privacy Policy</RouterLink>
      </div>

      <label class="optionRow" for="signup-updates">
        <input
          id="signup-updates"
          v-model="receiveUpdates"
          type="checkbox"
        >
        <span>Send me updates about new buildings and features</span>
      </label>
    </div>

    <p
    v-if="formMessage"
    class="formMessage"
    :class="{ 'formMessage--success': !messageIsError }"
    :role="messageIsError ? 'alert' : 'status'"
    >
    {{ formMessage }}
    </p>

    <button
    class="createAccount"
    type="submit"
    :disabled="requestingCode || verifyingSignup"
    >
    {{ verifyingSignup ? 'Creating Account...' : 'Create Account' }}
    </button>

    <div class="afterButtonText">
      Already have an account?
      <button
        class="signInButton"
        type="button"
        @click="logInAndSignUpStore.logIn()"
      >
        Sign in
      </button>
    </div>
  </form>
</template>

<style scoped>
.form {
  --auth-input-height: clamp(40px, 6dvh, 44px);

  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  width: min(440px, calc(100% - 24px));
  min-width: 0;
  margin: 0;
  padding: clamp(16px, 3.5dvh, 30px) clamp(14px, 4vw, 22px);
  border: 1px solid #e0d5c3;
  border-radius: 20px;
  background: #fffdf8;
  font-family: 'Inter', sans-serif;
}

.formTitle {
  margin-bottom: 8px;
  text-align: center;
}

.formTitle h1 {
  margin: 0;
  color: #2b2620;
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
}

.formTitle p {
  margin: 0;
  color: #7a6a54;
  font-size: 13px;
  line-height: 1;
}

.formColumn {
  display: flex;
  flex-direction: column;
  width: 100%;
  min-width: 0;
  margin-top: clamp(8px, 1.7dvh, 14px);
}

.formColumnTitle {
  margin: 0 0 4px 4px;
  color: #7a6a54;
  font-size: 12px;
  font-weight: 700;
}

.formColumn > input {
  box-sizing: border-box;
  width: 100%;
  height: var(--auth-input-height);
  padding: 0 clamp(10px, 3vw, 16px);
  border: 1.5px solid #e0d5c3;
  border-radius: 11px;
  outline: none;
  background: #fff;
  color: #7a6a54;
  font-family: inherit;
  font-size: 16px;
}

.formColumn > input::placeholder {
  color: #c8bba8;
  font-size: 13px;
}

.formColumn > input:focus,
.verificationInputs input:focus {
  border-color: #b8922a;
  box-shadow: 0 0 0 3px rgb(184 146 42 / 12%);
}

.codeHeader {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 4px 8px;
}

.codeHeader .formColumnTitle {
  margin-bottom: 4px;
}

.sendCodeButton {
  padding: 0 0 4px;
  border: 0;
  background: transparent;
  color: #b8922a;
  font-family: inherit;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}

.sendCodeButton:disabled {
  color: #aa9d87;
  cursor: default;
}

.verificationInputs {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: clamp(3px, 1vw, 7px);
  margin-top: 2px;
}

.verificationInputs input {
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
  height: clamp(38px, 6dvh, 50px);
  padding: 0;
  border: 1.5px solid #e0d5c3;
  border-radius: 11px;
  outline: none;
  background: #fff;
  color: #7a6a54;
  font-family: inherit;
  font-size: clamp(16px, 4vw, 23px);
  text-align: center;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 15px;
}

.optionRow {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #7a6a54;
  font-size: 12px;
  line-height: 1.4;
}

.optionRow:first-child {
  flex-wrap: wrap;
}

.optionRow input[type='checkbox'] {
  appearance: none;
  box-sizing: border-box;
  flex: 0 0 20px;
  width: 20px;
  height: 20px;
  margin: 0 4px 0 0;
  border: 1.5px solid #e0d5c3;
  border-radius: 5px;
  background: #fffdf8;
  cursor: pointer;
}

.optionRow input[type='checkbox']:checked {
  border-color: #b8922a;
  background-color: #b8922a;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 20 20'%3E%3Cpath d='m4 10 4 4 8-8' fill='none' stroke='white' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/svg%3E");
}

.optionRow a {
  color: #b8922a;
  text-decoration: none;
}

.optionRow a:hover {
  text-decoration: underline;
}

.formMessage {
  margin: 10px 0 0;
  color: #c43a2b;
  font-size: 12px;
  overflow-wrap: anywhere;
}

.formMessage--success {
  color: #5c895c;
}

.createAccount {
  width: 100%;
  min-height: var(--auth-input-height);
  margin-top: 16px;
  padding: 8px 12px;
  border: 0;
  border-radius: 14px;
  background: #b8922a;
  color: #fff;
  font-family: inherit;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
}

.createAccount:hover {
  background: #a78322;
}

.createAccount:disabled {
  opacity: 0.65;
  cursor: wait;
}

.afterButtonText {
  margin-top: clamp(12px, 2.5dvh, 20px);
  color: #7a6a54;
  font-size: 13px;
  text-align: center;
}

.signInButton {
  padding: 0;
  border: 0;
  background: none;
  color: #b8922a;
  font-family: inherit;
  font-size: inherit;
  font-weight: 700;
  cursor: pointer;
}

@media (min-width: 761px) and (max-height: 820px),
       (min-width: 761px) and (max-width: 1250px) {
  .form {
    zoom: 0.9;
  }
}

@media (min-width: 761px) and (max-height: 710px) {
  .form {
    zoom: 0.85;
  }
}
</style>