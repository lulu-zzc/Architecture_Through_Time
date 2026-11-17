<script setup>
import { reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  user: {
    type: Object,
    required: true,
  },
  countries: {
    type: Array,
    default: () => [],
  },
  saving: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['save'])

const form = reactive({
  username: '',
  email: '',
  bio: '',
  city: '',
  country: null,
})


function resetForm() {
  form.username = props.user.username ?? ''
  form.email = props.user.email ?? ''
  form.bio = props.user.bio ?? ''
  form.city = props.user.city ?? ''
  form.country = props.user.country ?? null
}

watch(() => props.user, resetForm, { immediate: true })

function submitForm() {
  const username = form.username.trim()

  if (!username) {
    ElMessage.warning('Please enter a username.')
    return
  }

  emit('save', {
    username,
    email: form.email.trim(),
    bio: form.bio.trim(),
    city: form.city.trim(),
    country: form.country,
  })
}
</script>

<template>
  <section class="editor-card" aria-labelledby="profile-title">
    <div class="card-heading">
      <h2 id="profile-title">Profile Info</h2>
      <p>Manage your personal profile information</p>
    </div>

    <form @submit.prevent="submitForm">
      <div class="field">
        <label for="profile-username">Username</label>
        <input
          id="profile-username"
          v-model="form.username"
          type="text"
          autocomplete="username"
          required
        >
      </div>

      <div class="field">
        <label for="profile-email">Email</label>
        <input
          id="profile-email"
          v-model="form.email"
          type="email"
          autocomplete="email"
          required
        >
      </div>

      <div class="field">
        <label for="profile-bio">Bio</label>
        <textarea
          id="profile-bio"
          v-model="form.bio"
          rows="3"
          placeholder="Tell us a little about yourself"
        ></textarea>
      </div>

      <div class="field-row">
        <div class="field">
          <label for="profile-city">City</label>
          <input
            id="profile-city"
            v-model="form.city"
            type="text"
            autocomplete="address-level2"
          >
        </div>

        <div class="field">
          <label for="profile-country">Country</label>
          <select
            id="profile-country"
            v-model="form.country"
            :disabled="countries.length === 0"
            autocomplete="country-name"
          >
            <option :value="null">Select a country</option>
            <option
              v-for="country in countries"
              :key="country.id"
              :value="country.id"
            >
              {{ country.name }}
            </option>
          </select>
        </div>
      </div>

      <div class="form-actions">
        <button
          class="cancel-button"
          type="button"
          :disabled="saving"
          @click="resetForm"
        >
          Cancel
        </button>

        <button class="save-button" type="submit" :disabled="saving">
          {{ saving ? 'Saving...' : 'Save Changes' }}
        </button>
      </div>
    </form>
  </section>
</template>

<style scoped>
.editor-card {
  width: 100%;
  max-width: 100%;
  margin-top: 0px;
  padding: 22px 24px 26px;
  border: 1.5px solid #e4d8c5;
  border-radius: 22px;
  background: #fffdf9;
}

.card-heading {
  margin-bottom: 18px;
}

.card-heading h2 {
  font-size: 20px;
  font-weight: 700;
  color:#2B2620;
}

.card-heading p {
  margin-top: 4px;
  color: #7A6A54;
  font-size: 13px;
}

.field {
  min-width: 0;
  margin-bottom: 14px;
}

.field label {
  display: block;
  margin-bottom: 7px;
  font-size: 13px;
  color: #7A6A54;
  font-weight: 700;
}

.field input,
.field select,
.field textarea {
  display: block;
  width: 100%;
  min-width: 0;
  padding: 0 15px;
  border: 1.5px solid #E0D5C3;
  border-radius: 10px;
  outline: none;
  background: #fff;
  color: #2B2620;
  font: inherit;
  font-size: 14.5px;
}

.field input,
.field select {
  height: 44px;
}

.field select {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.field textarea {
  min-height: 84px;
  height: auto;
  padding: 11px 15px;
  line-height: 1.5;
  resize: vertical;
  overflow-wrap: anywhere;
}


.field input:focus,
.field select:focus,
.field textarea:focus {
  border-color: #bd9426;
}

.field input[readonly],
.field select:disabled {
  background: #faf8f4;
}

.field small {
  display: block;
  margin-top: 6px;
  color: #8d8170;
  font-size: 12px;
}

.field-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 14px;
  margin-top: 20px;
}

.form-actions button {
  min-height: 42px;
  padding: 0 21px;
  border-radius: 11px;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.cancel-button {
  border: 1.5px solid #e4d8c5;
  background: #fffdf9;
  color: #302b25;
}

.save-button {
  border: 2px solid #B8922A;
  background: #B8922A;
  color: #fff;
}

.form-actions button:disabled {
  opacity: 0.6;
  cursor: wait;
}

@media (max-width: 760px) {
  .editor-card {
    margin-top: 0;
  }
}

@media (max-width: 600px) {
  .editor-card {
    padding: 20px 16px;
  }

  .field-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}

.editor-card,
.editor-card form {
  display: flex;
  flex-direction: column;
}

.editor-card form {
  flex: 1;
}

.form-actions {
  margin-top: auto;
}
</style>