import type { ReactNode } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { RequireAdmin, RequireAuth } from './auth';
import ErrorView from './components/ErrorView';
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import Verify from './pages/auth/Verify';
import Forgot from './pages/auth/Forgot';
import Reset from './pages/auth/Reset';
import Search from './pages/materials/Search';
import Upload from './pages/materials/Upload';
import Mine from './pages/materials/Mine';
import Detail from './pages/materials/Detail';
import Edit from './pages/materials/Edit';
import NotesList from './pages/notes/NotesList';
import NoteEditor from './pages/notes/NoteEditor';
import SetsList from './pages/flashcards/SetsList';
import SetEditor from './pages/flashcards/SetEditor';
import Study from './pages/flashcards/Study';
import Calendar from './pages/calendar/Calendar';
import AssessmentDetail from './pages/calendar/AssessmentDetail';
import ReminderSettings from './pages/calendar/ReminderSettings';
import Groups from './pages/Groups';
import Notifications from './pages/Notifications';
import Mailbox from './pages/Mailbox';
import Profile from './pages/Profile';
import Reports from './pages/admin/Reports';
import ReportDetail from './pages/admin/ReportDetail';
import Users from './pages/admin/Users';
import Catalog from './pages/admin/Catalog';
import Audit from './pages/admin/Audit';

const auth = (page: ReactNode) => <RequireAuth>{page}</RequireAuth>;
const admin = (page: ReactNode) => <RequireAuth><RequireAdmin>{page}</RequireAdmin></RequireAuth>;

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/materials" replace />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/verify" element={<Verify />} />
      <Route path="/password/forgot" element={<Forgot />} />
      <Route path="/password/reset" element={<Reset />} />
      <Route path="/dev/mailbox" element={<Mailbox />} />

      <Route path="/materials" element={auth(<Search />)} />
      <Route path="/materials/new" element={auth(<Upload />)} />
      <Route path="/materials/mine" element={auth(<Mine />)} />
      <Route path="/materials/:id" element={auth(<Detail />)} />
      <Route path="/materials/:id/edit" element={auth(<Edit />)} />
      <Route path="/notes" element={auth(<NotesList />)} />
      <Route path="/notes/:id" element={auth(<NoteEditor />)} />
      <Route path="/flashcards" element={auth(<SetsList />)} />
      <Route path="/flashcards/:id" element={auth(<SetEditor />)} />
      <Route path="/flashcards/:id/study" element={auth(<Study />)} />
      <Route path="/calendar" element={auth(<Calendar />)} />
      <Route path="/calendar/settings" element={auth(<ReminderSettings />)} />
      <Route path="/calendar/:id" element={auth(<AssessmentDetail />)} />
      <Route path="/groups" element={auth(<Groups />)} />
      <Route path="/notifications" element={auth(<Notifications />)} />
      <Route path="/account" element={auth(<Profile />)} />

      <Route path="/admin" element={<Navigate to="/admin/reports" replace />} />
      <Route path="/admin/reports" element={admin(<Reports />)} />
      <Route path="/admin/reports/:id" element={admin(<ReportDetail />)} />
      <Route path="/admin/users" element={admin(<Users />)} />
      <Route path="/admin/catalog" element={admin(<Catalog />)} />
      <Route path="/admin/audit" element={admin(<Audit />)} />

      <Route path="*" element={<ErrorView status={404} message="Puslapis nerastas." />} />
    </Routes>
  );
}
