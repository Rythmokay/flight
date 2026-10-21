const NAME_PATTERN = /^[A-Za-z][A-Za-z '-]{0,59}$/
const PASSPORT_PATTERN = /^[A-Za-z0-9]{6,12}$/
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function ageOn(dob, onDate) {
  const birth = new Date(dob)
  const date = new Date(onDate)
  let age = date.getFullYear() - birth.getFullYear()
  const m = date.getMonth() - birth.getMonth()
  if (m < 0 || (m === 0 && date.getDate() < birth.getDate())) age -= 1
  return age
}

function addMonths(isoDate, months) {
  const d = new Date(isoDate)
  d.setMonth(d.getMonth() + months)
  return d.toISOString().slice(0, 10)
}

export function emptyPassenger(type) {
  return {
    type,
    title: '',
    firstName: '',
    lastName: '',
    dateOfBirth: '',
    gender: '',
    nationality: 'IN',
    passportNumber: '',
    passportExpiry: '',
    passportIssuingCountry: 'IN',
    frequentFlyerNumber: '',
    mealPreference: 'STANDARD',
    specialAssistance: 'NONE',
    accompanyingAdultIndex: type === 'INF' ? '' : null,
  }
}

/** Mirrors the server's acceptance rules so customers get immediate feedback. */
export function validatePassenger(p, { firstTravelDate, lastTravelDate, international }) {
  const errors = {}
  if (!p.title) errors.title = 'Select a title'
  if (!p.firstName.trim()) errors.firstName = 'Enter the first name'
  else if (!NAME_PATTERN.test(p.firstName.trim())) errors.firstName = 'Use English letters only'
  if (!p.lastName.trim()) errors.lastName = 'Enter the last name'
  else if (!NAME_PATTERN.test(p.lastName.trim())) errors.lastName = 'Use English letters only'
  if (!p.gender) errors.gender = 'Select gender'

  if (!p.dateOfBirth) {
    errors.dateOfBirth = 'Enter the date of birth'
  } else {
    const age = ageOn(p.dateOfBirth, firstTravelDate)
    const ageAtEnd = ageOn(p.dateOfBirth, lastTravelDate)
    if (p.dateOfBirth > firstTravelDate) errors.dateOfBirth = 'Date of birth cannot be after travel'
    else if (p.type === 'ADT' && age < 12) errors.dateOfBirth = 'Adults must be 12 or older on the travel date'
    else if (p.type === 'CHD' && (age < 2 || age > 11)) errors.dateOfBirth = 'Children must be 2 to 11 years old'
    else if (p.type === 'INF' && ageAtEnd >= 2) errors.dateOfBirth = 'Infants must be under 2 for the whole journey'
  }

  if (international) {
    if (!p.nationality) errors.nationality = 'Select nationality'
    if (!p.passportNumber) errors.passportNumber = 'Passport number is required'
    else if (!PASSPORT_PATTERN.test(p.passportNumber)) errors.passportNumber = 'Enter a valid passport number'
    if (!p.passportIssuingCountry) errors.passportIssuingCountry = 'Select issuing country'
    if (!p.passportExpiry) errors.passportExpiry = 'Enter the expiry date'
    else if (p.passportExpiry < addMonths(lastTravelDate, 6)) {
      errors.passportExpiry = 'Must be valid for 6 months beyond your travel'
    }
  }

  if (p.frequentFlyerNumber && !/^[A-Za-z0-9]{6,15}$/.test(p.frequentFlyerNumber)) {
    errors.frequentFlyerNumber = 'Enter a valid membership number'
  }
  if (p.type === 'INF' && (p.accompanyingAdultIndex === '' || p.accompanyingAdultIndex === null)) {
    errors.accompanyingAdultIndex = 'Select the adult travelling with this infant'
  }
  return errors
}

export function validateContact(contact) {
  const errors = {}
  if (!EMAIL_PATTERN.test(contact.email || '')) errors.email = 'Enter a valid email address'
  if (!contact.phoneCountryCode) errors.phoneCountryCode = 'Select a code'
  if (!/^\d{6,15}$/.test(contact.phoneNumber || '')) errors.phoneNumber = 'Enter a valid mobile number'
  return errors
}

/** Converts form state to the API payload, dropping empty optional values. */
export function toPassengerPayload(p) {
  const clean = (v) => (v === '' || v === null ? undefined : v)
  return {
    type: p.type,
    title: p.title,
    firstName: p.firstName.trim(),
    lastName: p.lastName.trim(),
    dateOfBirth: p.dateOfBirth,
    gender: p.gender,
    nationality: clean(p.nationality),
    passportNumber: clean(p.passportNumber?.toUpperCase()),
    passportExpiry: clean(p.passportExpiry),
    passportIssuingCountry: clean(p.passportIssuingCountry),
    frequentFlyerNumber: clean(p.frequentFlyerNumber?.toUpperCase()),
    mealPreference: p.mealPreference,
    specialAssistance: p.specialAssistance,
    accompanyingAdultIndex: p.type === 'INF' ? Number(p.accompanyingAdultIndex) : undefined,
  }
}
