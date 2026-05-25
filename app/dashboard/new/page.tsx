"use client";
import { useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link"; 
import { ArrowLeft, Loader2 } from "lucide-react";

export default function NewReport() {
  const [title, setTitle] = useState("");
  const [reportText, setReportText] = useState("");
  const [reportType, setReportType] = useState("blood-test");
  const [loading, setLoading] = useState(false);
  const router = useRouter();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    const res = await fetch("/api/reports", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ title, originalText: reportText, reportType })
    });
    if (res.ok) {
      const data = await res.json();
      router.push(`/dashboard/reports/${data.id}`);
    }
    setLoading(false);
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm">
        <div className="max-w-7xl mx-auto px-4 py-4">
          <Link href="/dashboard" className="flex items-center gap-2 text-gray-600 hover:text-primary-600"><ArrowLeft size={20} /> Back to Dashboard</Link>
        </div>     s
      </nav>

      <main className="max-w-4xl mx-auto px-4 py-8">
        <h2 className="text-3xl font-bold mb-8">Upload New Report</h2>
        <form onSubmit={handleSubmit} className="bg-white p-8 rounded-xl shadow-sm space-y-6">
          <div>
            <label className="block text-sm font-medium mb-2">Report Title</label>
            <input type="text" value={title} onChange={(e) => setTitle(e.target.value)} placeholder="e.g., Blood Test - Jan 2024" className="w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-primary-500" required />
          </div>
          <div>
            <label className="block text-sm font-medium mb-2">Report Type</label>
            <select value={reportType} onChange={(e) => setReportType(e.target.value)} className="w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-primary-500">
              <option value="blood-test">Blood Test</option>
              <option value="radiology">Radiology</option>
              <option value="pathology">Pathology</option>
              <option value="other">Other</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium mb-2">Report Content</label>
            <textarea value={reportText} onChange={(e) => setReportText(e.target.value)} placeholder="Paste your clinical report text here..." rows={12} className="w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-primary-500" required />
          </div>
          <button type="submit" disabled={loading} className="w-full bg-primary-600 text-white py-3 rounded-lg hover:bg-primary-700 disabled:opacity-50 flex items-center justify-center gap-2">
            {loading ? <><Loader2 className="animate-spin" size={20} /> Analyzing...</> : "Analyze Report"}
          </button>
        </form>
      </main>
    </div>
  );
}
