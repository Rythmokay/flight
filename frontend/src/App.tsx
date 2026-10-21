import { BrowserRouter } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { BookingFlowProvider } from './context/BookingFlowContext'
import AppRoutes from './routes/AppRoutes'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <BookingFlowProvider>
          <AppRoutes />
        </BookingFlowProvider>
      </AuthProvider>
    </BrowserRouter>
  )
}
