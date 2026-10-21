import type { BookingStatus, CouponStatus, MealPreference, SpecialAssistance } from '../types/booking'
import type { Gender, Option, PassengerType, Title } from '../types/common'
import type { CabinClass, FlightStatus } from '../types/flight'
import type { SeatType } from '../types/seat'

export const AIRLINE = {
  name: 'Rythm Airways',
  designator: 'AX',
  loyaltyProgramme: 'Rythm Miles',
  supportPhone: '+91 124 456 7890',
}

/** Colour of a status badge. */
export type Tone = 'neutral' | 'info' | 'success' | 'warning' | 'danger' | 'gold'

export const CABINS: Option<CabinClass>[] = [
  { value: 'ECONOMY', label: 'Economy' },
  { value: 'BUSINESS', label: 'Business' },
]

export const PASSENGER_TYPES: Record<PassengerType, { label: string; hint: string }> = {
  ADT: { label: 'Adult', hint: '12+ years' },
  CHD: { label: 'Child', hint: '2-11 years' },
  INF: { label: 'Infant', hint: 'Under 2 years, on lap' },
}

/** Adults use Mr/Mrs/Ms/Dr; children and infants use Mstr/Miss. */
export const TITLES_BY_TYPE: Record<PassengerType, Option<Title>[]> = {
  ADT: [
    { value: 'MR', label: 'Mr' },
    { value: 'MRS', label: 'Mrs' },
    { value: 'MS', label: 'Ms' },
    { value: 'DR', label: 'Dr' },
  ],
  CHD: [
    { value: 'MSTR', label: 'Mstr' },
    { value: 'MISS', label: 'Miss' },
  ],
  INF: [
    { value: 'MSTR', label: 'Mstr' },
    { value: 'MISS', label: 'Miss' },
  ],
}

export const GENDERS: Option<Gender>[] = [
  { value: 'MALE', label: 'Male' },
  { value: 'FEMALE', label: 'Female' },
  { value: 'UNSPECIFIED', label: 'Unspecified (X)' },
]

export const MEAL_PREFERENCES: Option<MealPreference>[] = [
  { value: 'STANDARD', label: 'No preference' },
  { value: 'AVML', label: 'Asian vegetarian (AVML)' },
  { value: 'VLML', label: 'Vegetarian lacto-ovo (VLML)' },
  { value: 'VGML', label: 'Vegan (VGML)' },
  { value: 'MOML', label: 'Muslim (MOML)' },
  { value: 'KSML', label: 'Kosher (KSML)' },
  { value: 'DBML', label: 'Diabetic (DBML)' },
  { value: 'GFML', label: 'Gluten intolerant (GFML)' },
  { value: 'CHML', label: 'Child meal (CHML)' },
  { value: 'BBML', label: 'Baby meal (BBML)' },
]

export const SPECIAL_ASSISTANCE: Option<SpecialAssistance>[] = [
  { value: 'NONE', label: 'None required' },
  { value: 'WCHR', label: 'Wheelchair - can climb steps (WCHR)' },
  { value: 'WCHS', label: 'Wheelchair - cannot climb steps (WCHS)' },
  { value: 'WCHC', label: 'Wheelchair - fully immobile (WCHC)' },
  { value: 'BLND', label: 'Visually impaired (BLND)' },
  { value: 'DEAF', label: 'Hearing impaired (DEAF)' },
  { value: 'MAAS', label: 'Meet and assist (MAAS)' },
]

export const COUNTRIES: Option[] = [
  { value: 'IN', label: 'India' },
  { value: 'AE', label: 'United Arab Emirates' },
  { value: 'AU', label: 'Australia' },
  { value: 'BD', label: 'Bangladesh' },
  { value: 'CA', label: 'Canada' },
  { value: 'CN', label: 'China' },
  { value: 'FR', label: 'France' },
  { value: 'DE', label: 'Germany' },
  { value: 'HK', label: 'Hong Kong' },
  { value: 'ID', label: 'Indonesia' },
  { value: 'IT', label: 'Italy' },
  { value: 'JP', label: 'Japan' },
  { value: 'KW', label: 'Kuwait' },
  { value: 'MY', label: 'Malaysia' },
  { value: 'MV', label: 'Maldives' },
  { value: 'NP', label: 'Nepal' },
  { value: 'NL', label: 'Netherlands' },
  { value: 'NZ', label: 'New Zealand' },
  { value: 'OM', label: 'Oman' },
  { value: 'PH', label: 'Philippines' },
  { value: 'QA', label: 'Qatar' },
  { value: 'SA', label: 'Saudi Arabia' },
  { value: 'SG', label: 'Singapore' },
  { value: 'ZA', label: 'South Africa' },
  { value: 'KR', label: 'South Korea' },
  { value: 'ES', label: 'Spain' },
  { value: 'LK', label: 'Sri Lanka' },
  { value: 'CH', label: 'Switzerland' },
  { value: 'TH', label: 'Thailand' },
  { value: 'GB', label: 'United Kingdom' },
  { value: 'US', label: 'United States' },
]

export const DIAL_CODES: Option[] = [
  { value: '+91', label: '+91 India' },
  { value: '+971', label: '+971 UAE' },
  { value: '+974', label: '+974 Qatar' },
  { value: '+65', label: '+65 Singapore' },
  { value: '+66', label: '+66 Thailand' },
  { value: '+44', label: '+44 United Kingdom' },
  { value: '+1', label: '+1 USA / Canada' },
  { value: '+61', label: '+61 Australia' },
]

export const NET_BANKING_BANKS: Option[] = [
  { value: 'HDFC', label: 'HDFC Bank' },
  { value: 'ICICI', label: 'ICICI Bank' },
  { value: 'SBI', label: 'State Bank of India' },
  { value: 'AXIS', label: 'Axis Bank' },
  { value: 'KOTAK', label: 'Kotak Mahindra Bank' },
]

export const BOOKING_STATUS: Record<BookingStatus, { label: string; tone: Tone }> = {
  HELD: { label: 'Awaiting payment', tone: 'warning' },
  CONFIRMED: { label: 'Confirmed', tone: 'success' },
  CANCELLED: { label: 'Cancelled', tone: 'danger' },
  EXPIRED: { label: 'Expired', tone: 'neutral' },
}

export const FLIGHT_STATUS: Record<FlightStatus, { label: string; tone: Tone }> = {
  SCHEDULED: { label: 'On time', tone: 'success' },
  DELAYED: { label: 'Delayed', tone: 'warning' },
  BOARDING: { label: 'Boarding', tone: 'info' },
  GATE_CLOSED: { label: 'Gate closed', tone: 'warning' },
  DEPARTED: { label: 'Departed', tone: 'neutral' },
  LANDED: { label: 'Landed', tone: 'neutral' },
  CANCELLED: { label: 'Cancelled', tone: 'danger' },
}

export const COUPON_STATUS: Record<CouponStatus, string> = {
  PENDING: 'Not ticketed',
  OPEN: 'Ticketed',
  CHECKED_IN: 'Checked in',
  BOARDED: 'Boarded',
  REFUNDED: 'Refunded',
  VOID: 'Void',
}

export const SEAT_TYPES: Record<SeatType, { label: string; description: string }> = {
  STANDARD: { label: 'Standard', description: 'Regular legroom' },
  PREFERRED: { label: 'Preferred', description: 'Front of cabin, quicker exit' },
  EXTRA_LEGROOM: { label: 'Extra legroom', description: 'Exit row and bulkhead seats' },
  BUSINESS: { label: 'Business', description: 'Wide recliner with extra space' },
}
