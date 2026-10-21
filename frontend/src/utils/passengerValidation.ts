import type { ContactDetails, MealPreference, PassengerPayload, SpecialAssistance } from '../types/booking'
import type { Gender, IsoDate, PassengerType, Title } from '../types/common'

const NAME_PATTERN = /^[A-Za-z][A-Za-z '-]{0,59}$/
const PASSPORT_PATTERN = /^[A-Za-z0-9]{6,12}$/
const FREQUENT_FLYER_PATTERN = /^[A-Za-z0-9]{6,15}$/
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const MOBILE_PATTERN = /^\d{6,15}$/

/**
 * A passenger as typed into the form. Select boxes start empty (''), so `title` and `gender`
 * can be '' until the customer picks something.
 */
export interface PassengerFormValues {
  type: PassengerType
  /** 1 for "Adult 1", 2 for "Adult 2", and so on. */
  typeIndex: number
  title: Title | ''
  firstName: string
  lastName: string
  dateOfBirth: IsoDate | ''
  gender: Gender | ''
  nationality: string
  passportNumber: string
  passportExpiry: IsoDate | ''
  passportIssuingCountry: string
  frequentFlyerNumber: string
  mealPreference: MealPreference
  specialAssistance: SpecialAssistance
  /** For infants: the list position of their adult, as a string from the <select> ('' = not chosen). */
  accompanyingAdultIndex: string
}

/** Error messages keyed by form field name. */
export type FormErrors = Partial<Record<string, string>>

/** The facts about the trip that decide which rules apply. */
export interface TravelContext {
  firstTravelDate: IsoDate
  lastTravelDate: IsoDate
  international: boolean
}

export function emptyPassenger(type: PassengerType, typeIndex: number): PassengerFormValues {
  return {
    type,
    typeIndex,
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
    accompanyingAdultIndex: '',
  }
}

/** Age in whole years on a given date. */
function ageOn(dateOfBirth: IsoDate, onDate: IsoDate): number {
  const birth = new Date(dateOfBirth)
  const date = new Date(onDate)
  let age = date.getFullYear() - birth.getFullYear()
  const birthdayNotReachedYet =
    date.getMonth() < birth.getMonth() || (date.getMonth() === birth.getMonth() && date.getDate() < birth.getDate())
  if (birthdayNotReachedYet) {
    age -= 1
  }
  return age
}

function addMonths(isoDate: IsoDate, months: number): IsoDate {
  const date = new Date(isoDate)
  date.setMonth(date.getMonth() + months)
  return date.toISOString().slice(0, 10)
}

function validateName(value: string, label: string): string | undefined {
  if (!value.trim()) return `Enter the ${label}`
  if (!NAME_PATTERN.test(value.trim())) return 'Use English letters only'
  return undefined
}

function validateDateOfBirth(passenger: PassengerFormValues, trip: TravelContext): string | undefined {
  const dob = passenger.dateOfBirth
  if (!dob) return 'Enter the date of birth'
  if (dob > trip.firstTravelDate) return 'Date of birth cannot be after travel'

  const ageAtDeparture = ageOn(dob, trip.firstTravelDate)
  const ageAtEnd = ageOn(dob, trip.lastTravelDate)

  if (passenger.type === 'ADT' && ageAtDeparture < 12) return 'Adults must be 12 or older on the travel date'
  if (passenger.type === 'CHD' && (ageAtDeparture < 2 || ageAtDeparture > 11)) return 'Children must be 2 to 11 years old'
  if (passenger.type === 'INF' && ageAtEnd >= 2) return 'Infants must be under 2 for the whole journey'
  return undefined
}

/** Checks one passenger against the same rules the server uses, so mistakes show up instantly. */
export function validatePassenger(passenger: PassengerFormValues, trip: TravelContext): FormErrors {
  const errors: FormErrors = {}

  if (!passenger.title) errors.title = 'Select a title'
  errors.firstName = validateName(passenger.firstName, 'first name')
  errors.lastName = validateName(passenger.lastName, 'last name')
  if (!passenger.gender) errors.gender = 'Select gender'
  errors.dateOfBirth = validateDateOfBirth(passenger, trip)

  // International flights need a valid passport for everyone.
  if (trip.international) {
    if (!passenger.nationality) errors.nationality = 'Select nationality'
    if (!passenger.passportNumber) errors.passportNumber = 'Passport number is required'
    else if (!PASSPORT_PATTERN.test(passenger.passportNumber)) errors.passportNumber = 'Enter a valid passport number'
    if (!passenger.passportIssuingCountry) errors.passportIssuingCountry = 'Select issuing country'
    if (!passenger.passportExpiry) errors.passportExpiry = 'Enter the expiry date'
    else if (passenger.passportExpiry < addMonths(trip.lastTravelDate, 6)) {
      errors.passportExpiry = 'Must be valid for 6 months beyond your travel'
    }
  }

  if (passenger.frequentFlyerNumber && !FREQUENT_FLYER_PATTERN.test(passenger.frequentFlyerNumber)) {
    errors.frequentFlyerNumber = 'Enter a valid membership number'
  }
  if (passenger.type === 'INF' && passenger.accompanyingAdultIndex === '') {
    errors.accompanyingAdultIndex = 'Select the adult travelling with this infant'
  }

  return removeEmpty(errors)
}

export function validateContact(contact: ContactDetails): FormErrors {
  const errors: FormErrors = {}
  if (!EMAIL_PATTERN.test(contact.email)) errors.email = 'Enter a valid email address'
  if (!contact.phoneCountryCode) errors.phoneCountryCode = 'Select a code'
  if (!MOBILE_PATTERN.test(contact.phoneNumber)) errors.phoneNumber = 'Enter a valid mobile number'
  return errors
}

export function hasErrors(errors: FormErrors): boolean {
  return Object.keys(errors).length > 0
}

/** Drops fields whose check passed (value undefined), so only real errors remain. */
function removeEmpty(errors: FormErrors): FormErrors {
  const result: FormErrors = {}
  for (const [field, message] of Object.entries(errors)) {
    if (message) result[field] = message
  }
  return result
}

/** Converts a validated form passenger into what the booking API expects. */
export function toPassengerPayload(passenger: PassengerFormValues): PassengerPayload {
  // Optional text fields are left out of the request when empty.
  const optional = (value: string) => (value === '' ? undefined : value)

  return {
    type: passenger.type,
    title: passenger.title as Title,
    firstName: passenger.firstName.trim(),
    lastName: passenger.lastName.trim(),
    dateOfBirth: passenger.dateOfBirth,
    gender: passenger.gender as Gender,
    nationality: optional(passenger.nationality),
    passportNumber: optional(passenger.passportNumber.toUpperCase()),
    passportExpiry: optional(passenger.passportExpiry),
    passportIssuingCountry: optional(passenger.passportIssuingCountry),
    frequentFlyerNumber: optional(passenger.frequentFlyerNumber.toUpperCase()),
    mealPreference: passenger.mealPreference,
    specialAssistance: passenger.specialAssistance,
    accompanyingAdultIndex: passenger.type === 'INF' ? Number(passenger.accompanyingAdultIndex) : undefined,
  }
}
