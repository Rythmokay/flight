import { COUNTRIES, GENDERS, MEAL_PREFERENCES, PASSENGER_TYPES, SPECIAL_ASSISTANCE, TITLES_BY_TYPE } from '../../utils/constants'
import type { ChangeEvent } from 'react'
import type { IsoDate, Option } from '../../types/common'
import type { FormErrors, PassengerFormValues } from '../../utils/passengerValidation'
import SelectField from '../ui/SelectField'
import TextField from '../ui/TextField'
import styles from './PassengerForm.module.css'

interface PassengerFormProps {
  /** Position in the passenger list (0 for the first passenger). */
  index: number
  passenger: PassengerFormValues
  errors?: FormErrors
  onChange: (changes: Partial<PassengerFormValues>) => void
  /** International trips need passport details. */
  international: boolean
  /** Adults an infant can travel with, for the "Travelling on the lap of" list. */
  adultOptions: Option[]
  travelDate: IsoDate
}

export default function PassengerForm({
  index,
  passenger,
  errors = {},
  onChange,
  international,
  adultOptions,
  travelDate,
}: PassengerFormProps) {
  const meta = PASSENGER_TYPES[passenger.type]

  /** Returns a change handler that copies the input's value into `field`. */
  const set = (field: keyof PassengerFormValues) => (event: ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
    onChange({ [field]: event.target.value } as Partial<PassengerFormValues>)
  // Infants can only have a baby meal (BBML); everyone else can choose any meal except the baby meal.
  const meals = MEAL_PREFERENCES.filter((meal) =>
    passenger.type === 'INF' ? ['STANDARD', 'BBML'].includes(meal.value) : meal.value !== 'BBML',
  )

  return (
    <fieldset className={styles.card}>
      <legend className={styles.legend}>
        <span className={styles.number}>{index + 1}</span>
        <span>
          <strong>
            {meta.label} {passenger.typeIndex}
          </strong>
          <span className={styles.hint}>{meta.hint}</span>
        </span>
      </legend>

      <p className={styles.note}>Enter names exactly as they appear on the passport or government-issued photo ID.</p>

      <div className={styles.grid}>
        <SelectField
          label="Title"
          value={passenger.title}
          onChange={set('title')}
          options={TITLES_BY_TYPE[passenger.type]}
          placeholder="Select"
          error={errors.title}
        />
        <TextField
          label="First name and middle name"
          value={passenger.firstName}
          onChange={set('firstName')}
          autoComplete={index === 0 ? 'given-name' : 'off'}
          error={errors.firstName}
        />
        <TextField
          label="Last name (surname)"
          value={passenger.lastName}
          onChange={set('lastName')}
          autoComplete={index === 0 ? 'family-name' : 'off'}
          error={errors.lastName}
        />
        <TextField
          label="Date of birth"
          type="date"
          value={passenger.dateOfBirth}
          max={travelDate}
          onChange={set('dateOfBirth')}
          error={errors.dateOfBirth}
        />
        <SelectField
          label="Gender"
          value={passenger.gender}
          onChange={set('gender')}
          options={GENDERS}
          placeholder="Select"
          error={errors.gender}
        />
        <SelectField
          label="Nationality"
          value={passenger.nationality}
          onChange={set('nationality')}
          options={COUNTRIES}
          placeholder="Select"
          optional={!international}
          error={errors.nationality}
        />
      </div>

      {passenger.type === 'INF' && (
        <div className={styles.section}>
          <SelectField
            label="Travelling on the lap of"
            value={passenger.accompanyingAdultIndex ?? ''}
            onChange={set('accompanyingAdultIndex')}
            options={adultOptions}
            placeholder="Select an adult"
            error={errors.accompanyingAdultIndex}
            hint="Each adult can carry one infant"
          />
        </div>
      )}

      {international && (
        <div className={styles.section}>
          <h4 className={styles.sectionTitle}>Travel document (passport)</h4>
          <div className={styles.grid}>
            <TextField
              label="Passport number"
              value={passenger.passportNumber}
              onChange={(event) => onChange({ passportNumber: event.target.value.toUpperCase() })}
              error={errors.passportNumber}
            />
            <SelectField
              label="Issuing country"
              value={passenger.passportIssuingCountry}
              onChange={set('passportIssuingCountry')}
              options={COUNTRIES}
              placeholder="Select"
              error={errors.passportIssuingCountry}
            />
            <TextField
              label="Expiry date"
              type="date"
              value={passenger.passportExpiry}
              onChange={set('passportExpiry')}
              error={errors.passportExpiry}
              hint="Valid at least 6 months beyond travel"
            />
          </div>
        </div>
      )}

      <details className={styles.optional}>
        <summary>Frequent flyer, meal and assistance requests</summary>
        <div className={styles.grid}>
          {passenger.type !== 'INF' && (
            <TextField
              label="Rythm Miles number"
              value={passenger.frequentFlyerNumber}
              onChange={(event) => onChange({ frequentFlyerNumber: event.target.value.toUpperCase() })}
              optional
              placeholder="e.g. AX123456789"
              error={errors.frequentFlyerNumber}
            />
          )}
          <SelectField label="Meal preference" value={passenger.mealPreference} onChange={set('mealPreference')} options={meals} />
          {passenger.type !== 'INF' && (
            <SelectField
              label="Special assistance"
              value={passenger.specialAssistance}
              onChange={set('specialAssistance')}
              options={SPECIAL_ASSISTANCE}
            />
          )}
        </div>
      </details>
    </fieldset>
  )
}
