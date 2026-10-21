import type { Gender, IsoDate, IsoInstant, Title } from './common'

export type Role = 'CUSTOMER' | 'ADMIN'

export type LoyaltyTier = 'BLUE' | 'SILVER' | 'GOLD' | 'PLATINUM'

export interface UserProfile {
  id: number
  title: Title
  firstName: string
  lastName: string
  email: string
  phoneCountryCode: string
  phoneNumber: string
  dateOfBirth: IsoDate | null
  gender: Gender | null
  nationality: string | null
  role: Role
  /** Rythm Miles membership number, e.g. "AX100200300". */
  loyaltyNumber: string
  loyaltyTier: LoyaltyTier
  milesBalance: number
  memberSince: IsoInstant
}

export interface AuthResponse {
  accessToken: string
  tokenType: string
  expiresAt: IsoInstant
  user: UserProfile
}

export interface RegisterRequest {
  title: Title
  firstName: string
  lastName: string
  email: string
  phoneCountryCode: string
  phoneNumber: string
  dateOfBirth: IsoDate
  gender?: Gender
  nationality?: string
  password: string
  acceptTerms: boolean
}

export interface UpdateProfileRequest {
  title: Title
  firstName: string
  lastName: string
  phoneCountryCode: string
  phoneNumber: string
  dateOfBirth: IsoDate | null
  gender: Gender | null
  nationality: string | null
}

export interface ChangePasswordRequest {
  currentPassword: string
  newPassword: string
}
