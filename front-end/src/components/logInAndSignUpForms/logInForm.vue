<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {loginApi, requestEmailLoginCodeApi, verifyEmailLoginCodeApi,} from '@/api/login'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'
import router from '@/router'

const logInAndSignUpStore = useLogInAndSignUpStore()

const mode = ref('password')
const email = ref('')
const password = ref('')
const loading = ref(false)

const codeDigits = ref(Array(8).fill(''))
const codeInputs = []
const codeMessage = ref('')
const codeError = ref(false)
const requestingCode = ref(false)
const verifyingCode = ref(false)
const challengeId = ref('')
const requestedEmail = ref('')
const resendAt = ref(0)
const expiresAt = ref(0)
const now = ref(Date.now())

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
  clockTimer = window.setInterval(() => {
    now.value = Date.now()
  }, 1000)
})

onBeforeUnmount(() => {
  window.clearInterval(clockTimer)
})

function resetChallenge() {
  challengeId.value = ''
  requestedEmail.value = ''
  resendAt.value = 0
  expiresAt.value = 0
  codeDigits.value = Array(8).fill('')
  codeMessage.value = ''
  codeError.value = false
}

watch(email, value => {
  if (
    requestedEmail.value &&
    value.trim().toLowerCase() !== requestedEmail.value
  ) {
    resetChallenge()
  }
})

function switchMode(nextMode) {
  mode.value = nextMode
  codeMessage.value = ''
  codeError.value = false
}

function setCodeInput(element, index) {
  codeInputs[index] = element
}

function onCodeInput(event, index) {
  const digit = event.target.value.replace(/\D/g, '').slice(-1)
  codeDigits.value[index] = digit
  event.target.value = digit
  codeMessage.value = ''
  codeError.value = false

  if (digit && index < 7) {
    codeInputs[index + 1]?.focus()
  }
}

function onCodeKeydown(event, index) {
  if (event.key === 'Backspace' && !codeDigits.value[index] && index > 0) {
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
  const digits = event.clipboardData?.getData('text').replace(/\D/g, '').slice(0, 8 - startIndex)
  if (!digits) return

  event.preventDefault()
  codeMessage.value = ''
  codeError.value = false

  for (let offset = 0; offset < digits.length; offset += 1) {
    codeDigits.value[startIndex + offset] = digits[offset]
  }

  codeInputs[Math.min(startIndex + digits.length, 7)]?.focus()
}

function getRequestError(error, fallback) {
  return (error?.response?.data?.msg ||error?.response?.data?.detail ||error?.message ||fallback)
}

async function sendVerificationCode() {
  if (requestingCode.value ||verifyingCode.value ||resendRemaining.value > 0) {
    return
  }

  const currentEmail = email.value.trim().toLowerCase()
  codeMessage.value = ''
  codeError.value = false

  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(currentEmail)) {
    codeError.value = true
    codeMessage.value = 'Please enter a valid email address.'
    return
  }

  requestingCode.value = true

  try {
    const response = await requestEmailLoginCodeApi(currentEmail)
    if (response?.code !== 1 || !response.data?.challengeId) {
      throw new Error(response?.msg || 'Could not request a verification code.')
    }

    if (email.value.trim().toLowerCase() !== currentEmail) return

    const sentAt = Date.now()
    challengeId.value = response.data.challengeId
    requestedEmail.value = currentEmail
    expiresAt.value = sentAt + Number(response.data.expiresInSeconds ?? 600) * 1000
    resendAt.value = sentAt + Number(response.data.resendAfterSeconds ?? 60) * 1000
    now.value = sentAt
    codeDigits.value = Array(8).fill('')

    codeMessage.value ='If this email belongs to an account, a verification code has been sent.'
    await nextTick()
    codeInputs[0]?.focus()
  } catch (error) {
    codeError.value = true
    codeMessage.value = getRequestError(error, 'Could not request a verification code.',)
  } finally {
    requestingCode.value = false
  }
}

async function verifyEmailCode() {
  if (requestingCode.value || verifyingCode.value) return
  codeMessage.value = ''
  codeError.value = false

  if (!challengeId.value || codeExpired.value) {
    codeError.value = true
    codeMessage.value = 'This code has expired. Please request a new code.'
    return
  }

  const code = codeDigits.value.join('')
  if (!/^\d{8}$/.test(code)) {
    codeError.value = true
    codeMessage.value = 'Please enter the 8-digit verification code.'
    return
  }

  verifyingCode.value = true

  try {
    const response = await verifyEmailLoginCodeApi(challengeId.value,code,)

    if (response?.code !== 1 || !response.data?.token) {
      throw new Error(response?.msg || 'Invalid or expired verification code.')
    }

    logInAndSignUpStore.logInSuccess(response.data)
    ElMessage.success('Login successful')
    await router.push('/home')
  } catch (error) {
    codeError.value = true
    codeMessage.value = getRequestError(error,'Invalid or expired verification code.',)
  } finally {
    verifyingCode.value = false
  }
}

async function handleLogin() {
  if (!email.value || !password.value) {
    ElMessage.warning('Please enter your email and password')
    return
  }

  loading.value = true

  try {
    const result = await loginApi({
      email: email.value,
      password: password.value,
    })

    if (result.code === 1) {
      logInAndSignUpStore.logInSuccess(result.data)
      ElMessage.success('Login successful')
      router.push('/home')
    } else {
      ElMessage.error(result.msg || 'Email or password is incorrect')
    }
  } catch (error) {
    console.error('Login failed:', error)

    if (error?.response?.status === 401) {
      ElMessage.error('Email or password is incorrect')
    } else {
      ElMessage.error('Login failed. Please try again later.')
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="form">
    <div class="formLogo">
      <img
        src="@/assets/websiteLogo.png"
        alt="Architecture Through Time"
      >
    </div>

    <div class="formTitle">
      <div>Welcome</div>
      <div>Sign in to your account to continue exploring</div>
    </div>

    <div class="formColumn">
      <label class="formColumnTitle" for="login-email">
        EMAIL ADDRESS
      </label>
      <input
        id="login-email"
        v-model.trim="email"
        type="email"
        placeholder="you@example.com"
        autocomplete="email"
      >
    </div>

    <template v-if="mode === 'password'">
      <div class="formColumn">
        <label class="formColumnTitle" for="login-password">
          PASSWORD
        </label>
        <input
          id="login-password"
          v-model="password"
          type="password"
          placeholder="At least 12 characters with uppercase and lowercase letters"
          autocomplete="current-password"
          @keyup.enter="handleLogin"
        >
        <button type="button" class="forgetPasswordText" @click="switchMode('code')">
          Forgot password?
        </button>
      </div>

      <button
        type="button"
        class="signUpFormButton createAccount"
        :disabled="loading"
        @click="handleLogin"
      >
        {{ loading ? 'Logging in...' : 'Log In' }}
      </button>

      <div class="split">
        <span class="splitLine"></span>
        <span class="formText">or continue with</span>
        <span class="splitLine"></span>
      </div>

      <button
        type="button"
        class="signUpFormButton secondaryButton"
        @click="switchMode('code')"
      >
        Continue with Verification Code
      </button>
    </template>

    <template v-else>
        <div class="formColumn codeColumn">
            <label class="formColumnTitle" for="verification-digit-1">VERIFICATION CODE</label>

            <div class="verificationInputs">
            <input
                v-for="number in 8"
                :id="`verification-digit-${number}`"
                :key="number"
                :ref="element => setCodeInput(element, number - 1)"
                :value="codeDigits[number - 1]"
                :aria-label="`Verification code digit ${number}`"
                type="text"
                inputmode="numeric"
                pattern="[0-9]*"
                maxlength="1"
                :autocomplete="number === 1 ? 'one-time-code' : 'off'"
                :disabled="verifyingCode"
                @input="onCodeInput($event, number - 1)"
                @keydown="onCodeKeydown($event, number - 1)"
                @paste="onCodePaste($event, number - 1)"
            >
            </div>
        </div>

        <button
            type="button"
            class="signUpFormButton createAccount codeSendButton"
            :disabled="requestingCode || verifyingCode"
            @click="challengeId && !codeExpired? verifyEmailCode(): sendVerificationCode()"
        >
            {{requestingCode? 'Sending...': verifyingCode ? 'Verifying...': challengeId && !codeExpired ? 'Verify & Sign In': 'Send verification code'}}
        </button>

        <p
            v-if="codeMessage"
            class="codeMessage"
            :class="{ 'codeMessage--error': codeError }"
            :role="codeError ? 'alert' : 'status'"
        >
            {{ codeMessage }}
        </p>

        <div v-if="challengeId" class="resendRow">
            <span v-if="resendRemaining > 0">
            Resend code in {{ resendTime }}
            </span>
            <button
            v-else
            type="button"
            class="resendButton"
            :disabled="requestingCode || verifyingCode"
            @click="sendVerificationCode"
            >
            Resend code
            </button>
        </div>

        <div class="split">
            <span class="splitLine"></span>
            <span class="formText">or continue with</span>
            <span class="splitLine"></span>
        </div>

        <button
            type="button"
            class="signUpFormButton secondaryButton"
            @click="switchMode('password')"
        >
            Continue with Password
        </button>
    </template>

    <div class="afterButtonText formText">
      Don't have an account?
      <button
        type="button"
        class="createAccountLink"
        @click="logInAndSignUpStore.signUp()"
      >
        Create account
      </button>
    </div>
  </div>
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

.formLogo {
  display: flex;
  width: 56px;
  height: 56px;
  align-items: center;
  justify-content: center;
  align-self: center;
  border: 2px solid #e0d5c3;
  border-radius: 15px;
  background: #f4eee3;
}

.formLogo img {
  display: block;
  width: 51px;
}

.formTitle {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-top: 5px;
  margin-bottom: 15px;
  text-align: center;
}

.formTitle div:first-child {
  margin-bottom: 5px;
  color: #2b2620;
  font-size: 24px;
  font-weight: 700;
}

.formTitle div:last-child {
  color: #7a6a54;
  font-size: 13px;
  font-weight: 400;
}

.formColumn {
  display: flex;
  flex-direction: column;
  align-self: center;
  width: 100%;
  min-width: 0;
  margin-top: clamp(8px, 1.7dvh, 14px);
}

.formColumnTitle {
  color: #7a6a54;
  font-size: 13px;
  font-weight: 700;
}

.formColumn > input {
  box-sizing: border-box;
  width: 100%;
  height: var(--auth-input-height);
  margin-top: 5px;
  padding: 0 clamp(10px, 3vw, 16px);
  border: 1.5px solid #e0d5c3;
  border-radius: 10px;
  outline: none;
  background: #fff;
  color: #7a6a54;
  font: inherit;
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

.forgetPasswordText {
  align-self: flex-end;
  margin-top: 5px;
  padding: 0;
  border: 0;
  background: transparent;
  color: #b8922a;
  font: inherit;
  font-size: 12px;
  cursor: pointer;
}

.formText {
  color: #7a6a54;
  font-size: 12px;
  font-weight: 400;
}

.signUpFormButton {
  box-sizing: border-box;
  display: block;
  align-self: center;
  width: 100%;
  min-height: var(--auth-input-height);
  padding: 8px 12px;
  border-radius: 10px;
  font: inherit;
  cursor: pointer;
}

.createAccount {
  margin-top: clamp(14px, 3dvh, 24px);
  margin-bottom: 5px;
  border: 0;
  background: #b8922a;
  color: #fff;
  font-size: 15px;
  font-weight: 700;
}

.createAccount:disabled {
  opacity: 0.65;
  cursor: wait;
}

.secondaryButton {
  margin-top: 15px;
  border: 1.5px solid #e0d5c3;
  background: #fff;
  color: #2b2620;
  font-size: 13px;
  font-weight: 400;
}

.split {
  display: flex;
  align-items: center;
  justify-content: space-between;
  align-self: center;
  width: 100%;
  gap: 10px;
  margin-top: 10px;
}

.splitLine {
  display: block;
  flex: 1;
  height: 1.5px;
  background: #e0d5c3;
}

.afterButtonText {
  margin-top: clamp(12px, 2.5dvh, 20px);
  text-align: center;
  font-size: 13px;
}

.createAccountLink {
  padding: 0;
  border: 0;
  background: transparent;
  color: #b8922a;
  font: inherit;
  font-weight: 700;
  cursor: pointer;
}

.codeColumn {
  margin-top: clamp(10px, 2dvh, 18px);
}

.verificationInputs {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: clamp(3px, 1vw, 7px);
  margin-top: 8px;
  margin-bottom: 6.5px;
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
  font: inherit;
  font-size: clamp(16px, 4vw, 23px);
  text-align: center;
}

.codeMessage {
  align-self: center;
  width: 100%;
  margin: 8px 0 0;
  color: #7a6a54;
  font-size: 12px;
  line-height: 1.4;
  overflow-wrap: anywhere;
}

.codeMessage--error {
  color: #c2382b;
}

.resendRow {
  align-self: center;
  width: 100%;
  margin-top: 8px;
  color: #7a6a54;
  font-size: 12px;
  text-align: center;
}

.resendButton {
  padding: 0;
  border: 0;
  background: transparent;
  color: #b8922a;
  font: inherit;
  font-weight: 700;
  cursor: pointer;
}

.resendButton:disabled {
  opacity: 0.5;
  cursor: wait;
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