import { NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { authOptions } from "@/app/api/auth/[...nextauth]/route";
import { prisma } from "@/lib/prisma";
import { interpretReport } from "@/lib/openai";

export async function GET() {
  const session = await getServerSession(authOptions);
  if (!session?.user?.id) return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  const reports = await prisma.report.findMany({ where: { userId: session.user.id }, orderBy: { createdAt: 'desc' } });
  return NextResponse.json(reports);
}

export async function POST(req: Request) {
  const session = await getServerSession(authOptions);
  if (!session?.user?.id) return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  try {
    const { title, originalText, reportType } = await req.json();
    const interpretation = await interpretReport(originalText);
    const report = await prisma.report.create({
      data: { userId: session.user.id, title, originalText, interpretation, reportType }
    });
    return NextResponse.json(report);
  } catch (error: any) {
    console.error("Report error:", error);
    return NextResponse.json({ error: error?.message || String(error) }, { status: 500 });
  }
}
