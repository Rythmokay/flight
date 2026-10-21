import { COUNTRIES, GENDERS, MEAL_PREFERENCES, PASSENGER_TYPES, SPECIAL_ASSISTANCE, TITLES_BY_TYPE } from '../../utils/constants'
import SelectField from '../ui/SelectField'
import TextField from '../ui/TextField'
import styles from './PassengerForm.module.css'

export default function PassengerForm({ index, passenger, errors = {}, onChange, international, adultOptions, travelDate }) {
  const meta = PASSENGER_TYPES[passenger.type]
  const set = (field) => (e) => onChange({ [field]: e.target.value })
  const meals = MEAL_PREFERENCES.filter((m) =>
    passenger.type === 'INF' ? ['STANDARD', 'BBML'].includes(m.value) : m.value !== 'BBML',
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
              onChange={(e) => onChange({ passportNumber: e.target.value.toUpperCase() })}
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
              label="Altair Miles number"
              value={passenger.frequentFlyerNumber}
              onChange={(e) => onChange({ frequentFlyerNumber: e.target.value.toUpperCase() })}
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
