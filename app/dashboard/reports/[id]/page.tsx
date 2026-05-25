"use client";
import { useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";
import Link from "next/link";
import { ArrowLeft, FileText, Brain } from "lucide-react";

export default function ReportView() {
  const params = useParams();
  const router = useRouter();
  const [report, setReport] = useState<any>(null);

  useEffect(() => {
    fetch(`/api/reports/${params.id}`)
      .then(res => res.ok ? res.json() : router.push("/dashboard"))
      .then(data => setReport(data));
  }, [params.id]);

  if (!report) return <div className="min-h-screen flex items-center justify-center">Loading...</div>;

  return (
    <div className="min-h-screen bg-gray-50">
      <nav className="bg-white shadow-sm">
        <div className="max-w-7xl mx-auto px-4 py-4">
          <Link href="/dashboard" className="flex items-center gap-2 text-gray-600 hover:text-primary-600"><ArrowLeft size={20} /> Back to Dashboard</Link>
        </div>
      </nav>

      <main className="max-w-6xl mx-auto px-4 py-8">
        <h2 className="text-3xl font-bold mb-2">{report.title}</h2>
        <p className="text-gray-500 mb-8">{new Date(report.createdAt).toLocaleDateString()}</p>

        <div className="grid lg:grid-cols-2 gap-8">
          <div className="bg-white p-6 rounded-xl shadow-sm">
            <div className="flex items-center gap-2 mb-4">
              <FileText className="text-primary-600" size={24} />
              <h3 className="text-xl font-semibold">Original Report</h3>
            </div>
            <div className="bg-gray-50 p-4 rounded-lg max-h-96 overflow-y-auto">
              <pre className="whitespace-pre-wrap text-sm">{report.originalText}</pre>
            </div>
          </div>

          <div className="bg-white p-6 rounded-xl shadow-sm">
            <div className="flex items-center gap-2 mb-4">
              <Brain className="text-primary-600" size={24} />
              <h3 className="text-xl font-semibold">AI Interpretation</h3>
            </div>
            <div className="prose max-w-none max-h-96 overflow-y-auto">
              <p className="text-gray-700 leading-relaxed">{report.interpretation}</p>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}
