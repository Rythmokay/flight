import { Route, Routes } from 'react-router-dom'
import AppLayout from '../components/layout/AppLayout'
import { AdminRoute, ProtectedRoute } from '../components/layout/ProtectedRoute'
import HomePage from '../pages/HomePage'
import SearchResultsPage from '../pages/SearchResultsPage'
import LoginPage from '../pages/LoginPage'
import RegisterPage from '../pages/RegisterPage'
import PassengerDetailsPage from '../pages/PassengerDetailsPage'
import SeatSelectionPage from '../pages/SeatSelectionPage'
import PaymentPage from '../pages/PaymentPage'
import ConfirmationPage from '../pages/ConfirmationPage'
import MyTripsPage from '../pages/MyTripsPage'
import ProfilePage from '../pages/ProfilePage'
import ManageBookingPage from '../pages/ManageBookingPage'
import BookingDetailPage from '../pages/BookingDetailPage'
import CheckInPage from '../pages/CheckInPage'
import BoardingPassesPage from '../pages/BoardingPassesPage'
import FlightStatusPage from '../pages/FlightStatusPage'
import AdminPage from '../pages/admin/AdminPage'
import NotFoundPage from '../pages/NotFoundPage'

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route index element={<HomePage />} />
        <Route path="flights" element={<SearchResultsPage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />

        <Route path="manage-booking" element={<ManageBookingPage />} />
        <Route path="trips/:pnr" element={<BookingDetailPage />} />
        <Route path="booking/:pnr/seats" element={<SeatSelectionPage />} />
        <Route path="booking/:pnr/payment" element={<PaymentPage />} />
        <Route path="booking/:pnr/confirmation" element={<ConfirmationPage />} />

        <Route path="check-in" element={<CheckInPage />} />
        <Route path="check-in/:pnr/boarding-passes" element={<BoardingPassesPage />} />
        <Route path="flight-status" element={<FlightStatusPage />} />

        <Route element={<ProtectedRoute />}>
          <Route path="booking/passengers" element={<PassengerDetailsPage />} />
          <Route path="account/trips" element={<MyTripsPage />} />
          <Route path="account/profile" element={<ProfilePage />} />
        </Route>

        <Route element={<AdminRoute />}>
          <Route path="admin" element={<AdminPage />} />
        </Route>

        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
