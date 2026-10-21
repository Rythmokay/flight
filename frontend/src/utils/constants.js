export const AIRLINE = {
  name: 'Altair Airways',
  designator: 'AX',
  loyaltyProgramme: 'Altair Miles',
  supportPhone: '+91 124 456 7890',
}

export const CABINS = [
  { value: 'ECONOMY', label: 'Economy' },
  { value: 'BUSINESS', label: 'Business' },
]

export const PASSENGER_TYPES = {
  ADT: { label: 'Adult', hint: '12+ years' },
  CHD: { label: 'Child', hint: '2-11 years' },
  INF: { label: 'Infant', hint: 'Under 2 years, on lap' },
}

export const TITLES_BY_TYPE = {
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

export const GENDERS = [
  { value: 'MALE', label: 'Male' },
  { value: 'FEMALE', label: 'Female' },
  { value: 'UNSPECIFIED', label: 'Unspecified (X)' },
]

export const MEAL_PREFERENCES = [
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

export const SPECIAL_ASSISTANCE = [
  { value: 'NONE', label: 'None required' },
  { value: 'WCHR', label: 'Wheelchair - can climb steps (WCHR)' },
  { value: 'WCHS', label: 'Wheelchair - cannot climb steps (WCHS)' },
  { value: 'WCHC', label: 'Wheelchair - fully immobile (WCHC)' },
  { value: 'BLND', label: 'Visually impaired (BLND)' },
  { value: 'DEAF', label: 'Hearing impaired (DEAF)' },
  { value: 'MAAS', label: 'Meet and assist (MAAS)' },
]

export const COUNTRIES = [
  ['IN', 'India'], ['AE', 'United Arab Emirates'], ['AU', 'Australia'], ['BD', 'Bangladesh'],
  ['CA', 'Canada'], ['CN', 'China'], ['FR', 'France'], ['DE', 'Germany'], ['HK', 'Hong Kong'],
  ['ID', 'Indonesia'], ['IT', 'Italy'], ['JP', 'Japan'], ['KW', 'Kuwait'], ['MY', 'Malaysia'],
  ['MV', 'Maldives'], ['NP', 'Nepal'], ['NL', 'Netherlands'], ['NZ', 'New Zealand'], ['OM', 'Oman'],
  ['PH', 'Philippines'], ['QA', 'Qatar'], ['SA', 'Saudi Arabia'], ['SG', 'Singapore'],
  ['ZA', 'South Africa'], ['KR', 'South Korea'], ['ES', 'Spain'], ['LK', 'Sri Lanka'],
  ['CH', 'Switzerland'], ['TH', 'Thailand'], ['GB', 'United Kingdom'], ['US', 'United States'],
].map(([value, label]) => ({ value, label }))

export const DIAL_CODES = [
  { value: '+91', label: '+91 India' },
  { value: '+971', label: '+971 UAE' },
  { value: '+974', label: '+974 Qatar' },
  { value: '+65', label: '+65 Singapore' },
  { value: '+66', label: '+66 Thailand' },
  { value: '+44', label: '+44 United Kingdom' },
  { value: '+1', label: '+1 USA / Canada' },
  { value: '+61', label: '+61 Australia' },
]

export const NET_BANKING_BANKS = [
  { value: 'HDFC', label: 'HDFC Bank' },
  { value: 'ICICI', label: 'ICICI Bank' },
  { value: 'SBI', label: 'State Bank of India' },
  { value: 'AXIS', label: 'Axis Bank' },
  { value: 'KOTAK', label: 'Kotak Mahindra Bank' },
]

export const BOOKING_STATUS = {
  HELD: { label: 'Awaiting payment', tone: 'warning' },
  CONFIRMED: { label: 'Confirmed', tone: 'success' },
  CANCELLED: { label: 'Cancelled', tone: 'danger' },
  EXPIRED: { label: 'Expired', tone: 'neutral' },
}

export const FLIGHT_STATUS = {
  SCHEDULED: { label: 'On time', tone: 'success' },
  DELAYED: { label: 'Delayed', tone: 'warning' },
  BOARDING: { label: 'Boarding', tone: 'info' },
  GATE_CLOSED: { label: 'Gate closed', tone: 'warning' },
  DEPARTED: { label: 'Departed', tone: 'neutral' },
  LANDED: { label: 'Landed', tone: 'neutral' },
  CANCELLED: { label: 'Cancelled', tone: 'danger' },
}

export const COUPON_STATUS = {
  PENDING: 'Not ticketed',
  OPEN: 'Ticketed',
  CHECKED_IN: 'Checked in',
  BOARDED: 'Boarded',
  REFUNDED: 'Refunded',
  VOID: 'Void',
}

export const SEAT_TYPES = {
  STANDARD: { label: 'Standard', description: 'Regular legroom' },
  PREFERRED: { label: 'Preferred', description: 'Front of cabin, quicker exit' },
  EXTRA_LEGROOM: { label: 'Extra legroom', description: 'Exit row and bulkhead seats' },
  BUSINESS: { label: 'Business', description: 'Wide recliner with extra space' },
}
