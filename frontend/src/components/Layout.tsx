import { NavLink, Outlet } from 'react-router-dom'
import type { User } from '../api/auth'
import { logout } from '../api/auth'

export default function Layout({ user }: { user: User }) {
    const link = 'px-3 py-2 text-white hover:bg-white/10'

    async function handleLogout() {
        await logout()
        window.location.href = '/'
    }

    return (
        <div>
            <nav className="flex items-center justify-between bg-panel">
                <div className="flex">
                    <NavLink to="/" className={link}>Polls</NavLink>
                    <NavLink to="/create" className={link}>Create</NavLink>
                    <NavLink to="/mine" className={link}>My polls</NavLink>
                    <NavLink to="/voted" className={link}>Voted on</NavLink>
                </div>

                <div className="flex items-center">
                    <div className="bg-accent px-3 py-2 text-white">{user.name}</div>
                    <button className={link} onClick={handleLogout}>
                        Logout
                    </button>
                </div>
            </nav>
            <main className="p-4">
                <Outlet context={user} />
            </main>
        </div>
    )
}