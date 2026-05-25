"use client";
import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { signOut, useSession } from "next-auth/react";
import Link from "next/link";
import { FileText, Plus, LogOut } from "lucide-react";

export default function Dashboard() {
  const { data: session, status } = useSession();
  const router = useRouter();
  const [reports, setReports] = useState<any[]>([]);

  useEffect(() => {
    if (status === "unauthenticated") router.push("/login");
    if (status === "authenticated") fetchReports();
  }, [status]);

  const fetchReports = async () => {
    const res = await fetch("/api/reports");
    if (res.ok) setReports(await res.json());
  };

  const deleteReport = async (id: string) => {
    await fetch(`/api/reports/${id}`, { method: "DELETE" });
    fetchReports();
  };

  if (status === "loading") return <div className="min-h-screen flex items-center justify-center">Loading...</div>;

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm">
        <div className="max-w-7xl mx-auto px-4 py-4 flex justify-between items-center">
          <h1 className="text-2xl font-bold text-primary-600">MediExplain AI</h1>
          <div className="flex items-center gap-4">
            <span className="text-gray-600">Welcome, {session?.user?.name}</span>
            <button onClick={() => signOut()} className="flex items-center gap-2 text-gray-600 hover:text-red-600"><LogOut size={20} /> Logout</button>
          </div>
        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-4 py-8">
        <div className="flex justify-between items-center mb-8">
          <h2 className="text-3xl font-bold">My Reports</h2>
          <Link href="/dashboard/new" className="flex items-center gap-2 bg-primary-600 text-white px-6 py-3 rounded-lg hover:bg-primary-700"><Plus size={20} /> New Report</Link>
        </div>

        {reports.length === 0 ? (
          <div className="text-center py-16 bg-white rounded-xl">
            <FileText className="w-16 h-16 text-gray-400 mx-auto mb-4" />
            <p className="text-gray-600 mb-4">No reports yet. Upload your first clinical report!</p>
            <Link href="/dashboard/new" className="text-primary-600 hover:underline">Create New Report</Link>
          </div>
        ) : (
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
            {reports.map((report) => (
              <div key={report.id} className="bg-white p-6 rounded-xl shadow-sm hover:shadow-md transition">
                <h3 className="font-semibold text-lg mb-2">{report.title}</h3>
                <p className="text-sm text-gray-500 mb-4">{new Date(report.createdAt).toLocaleDateString()}</p>
                <div className="flex gap-2">
                  <Link href={`/dashboard/reports/${report.id}`} className="flex-1 text-center bg-primary-600 text-white py-2 rounded hover:bg-primary-700">View</Link>
                  <button onClick={() => deleteReport(report.id)} className="px-4 py-2 border border-red-300 text-red-600 rounded hover:bg-red-50">Delete</button>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
