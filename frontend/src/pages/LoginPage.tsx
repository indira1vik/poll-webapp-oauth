const providers = [
    { id: 'github', label: 'GitHub' },
    { id: 'google', label: 'Google' }
]

export default function LoginPage() {
    return (
        <div className="mx-auto mt-24 max-w-md space-y-4 border border-line bg-white p-6">
            <h1 className="text-2xl font-semibold">Polls</h1>
            <p>Create polls, vote once, and watch the results update live.</p>

            <div className="space-y-2">
                {providers.map((p) =>
                    <a
                        key={p.id}
                        href={`http://localhost:8080/oauth2/authorization/${p.id}`}
                        className="block bg-panel px-4 py-2 text-center text-white hover:bg-accent"
                    >
                        Continue with {p.label}
                    </a>
                )}
            </div>
        </div>
    )
}