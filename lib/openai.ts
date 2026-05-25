import OpenAI from 'openai';

function getFallbackInterpretation(reportText: string): string {
  const text = reportText.toLowerCase();
  const lines = reportText.split('\n').filter(l => l.trim());
  let result = "📋 Report Summary (AI Offline - Fallback Mode)\n\n";
  result += "Your report has been received. Here is a basic summary:\n\n";
  if (text.includes('hemoglobin') || text.includes('hb') || text.includes('rbc') || text.includes('wbc')) {
    result += "🩸 Blood Test Detected\n";
    result += "• This appears to be a blood/CBC report.\n";
    result += "• Key values have been noted. Please consult your doctor for detailed interpretation.\n\n";
  }
  if (text.includes('x-ray') || text.includes('mri') || text.includes('ct scan') || text.includes('ultrasound')) {
    result += "🔬 Imaging Report Detected\n";
    result += "• This appears to be a radiology/imaging report.\n";
    result += "• Please consult your radiologist or doctor for detailed interpretation.\n\n";
  }
  result += "📌 Report Contents (" + lines.length + " lines):\n";
  lines.slice(0, 5).forEach(line => { result += "• " + line.trim() + "\n"; });
  if (lines.length > 5) result += `• ... and ${lines.length - 5} more lines.\n`;
  result += "\n⚠️ Note: To get full AI-powered interpretation, please add your OpenAI API key in the .env file.";
  return result;
}

export async function interpretReport(reportText: string): Promise<string> {
  if (!process.env.OPENAI_API_KEY || process.env.OPENAI_API_KEY.startsWith('sk-your')) {
    return getFallbackInterpretation(reportText);
  }
  try {
    const openai = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });
    const response = await openai.chat.completions.create({
      model: "gpt-4-turbo-preview",
      messages: [
        {
          role: "system",
          content: "You are a medical expert assistant. Interpret clinical reports in simple, easy-to-understand language for patients. Explain medical terms, highlight important findings, and provide context. Be empathetic and clear."
        },
        {
          role: "user",
          content: `Please interpret this clinical report in simple language:\n\n${reportText}`
        }
      ],
      temperature: 0.7,
      max_tokens: 1500
    });
    return response.choices[0].message.content || "Unable to generate interpretation.";
  } catch (e) {
    return getFallbackInterpretation(reportText);
  }
}
