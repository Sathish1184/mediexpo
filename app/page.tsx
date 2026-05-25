 import Link from "next/link";
import { FileText, Brain, Shield, Zap } from "lucide-react";

export default function Home() {
  return (
    <div className="min-h-screen">
      <nav className="bg-white shadow-sm">
        <div className="max-w-7xl mx-auto px-4 py-4 flex justify-between items-center">
          <h1 className="text-2xl font-bold text-primary-600">MediExplain AI</h1>
          <div className="space-x-4">
            <Link href="/login" className="text-gray-600 hover:text-primary-600">Login</Link>
            <Link href="/register" className="bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700">Sign Up</Link>
          </div>
        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-4 py-16">
        <div className="text-center mb-16">
          <h2 className="text-5xl font-bold text-gray-900 mb-4">Understand Your Medical Reports</h2>
          <p className="text-xl text-gray-600 mb-8">AI-powered interpretation of clinical reports in simple, easy-to-understand language</p>
          <Link href="/register" className="bg-primary-600 text-white px-8 py-3 rounded-lg text-lg hover:bg-primary-700 inline-block">Get Started Free</Link>
        </div>

        <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-8 mt-16">
          <div className="bg-white p-6 rounded-xl shadow-sm">
            <FileText className="w-12 h-12 text-primary-600 mb-4" />
            <h3 className="text-xl font-semibold mb-2">Upload Reports</h3>
            <p className="text-gray-600">Upload PDF, images, or paste text from your clinical reports</p>
          </div>
          <div className="bg-white p-6 rounded-xl shadow-sm">
            <Brain className="w-12 h-12 text-primary-600 mb-4" />
            <h3 className="text-xl font-semibold mb-2">AI Analysis</h3>
            <p className="text-gray-600">Advanced AI interprets complex medical terminology</p>
          </div>
          <div className="bg-white p-6 rounded-xl shadow-sm">
            <Zap className="w-12 h-12 text-primary-600 mb-4" />
            <h3 className="text-xl font-semibold mb-2">Instant Results</h3>
            <p className="text-gray-600">Get clear explanations in seconds</p>
          </div>
          <div className="bg-white p-6 rounded-xl shadow-sm">
            <Shield className="w-12 h-12 text-primary-600 mb-4" />
            <h3 className="text-xl font-semibold mb-2">Secure & Private</h3>
            <p className="text-gray-600">Your medical data is encrypted and protected</p>
          </div>
        </div>
      </main>
    </div>
  );
}
