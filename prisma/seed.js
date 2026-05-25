const { PrismaClient } = require('@prisma/client');
const bcrypt = require('bcryptjs');

const prisma = new PrismaClient();

async function main() {
  const hashedPassword = await bcrypt.hash('Admin@123', 10);

  const admin = await prisma.user.upsert({
    where: { email: 'admin@mediexp.com' },
    update: {},
    create: {
      email: 'admin@mediexp.com',
      name: 'Admin User',
      password: hashedPassword
    }
  });

  console.log('Admin created:', admin.email);

  const reports = [
    {
      title: 'Complete Blood Count (CBC)',
      reportType: 'blood-test',
      originalText: `COMPLETE BLOOD COUNT REPORT
Patient: John Doe | Age: 45 | Date: 2024-01-15

TEST RESULTS:
Hemoglobin (Hb): 11.2 g/dL [Normal: 13.5-17.5]  *** LOW ***
RBC Count: 3.8 million/uL [Normal: 4.5-5.5]  *** LOW ***
WBC Count: 11,500/uL [Normal: 4,500-11,000]  *** HIGH ***
Platelets: 180,000/uL [Normal: 150,000-400,000]  NORMAL
Hematocrit: 34% [Normal: 41-53%]  *** LOW ***
MCV: 72 fL [Normal: 80-100]  *** LOW ***
MCH: 22 pg [Normal: 27-33]  *** LOW ***
Neutrophils: 78% [Normal: 50-70%]  *** HIGH ***
Lymphocytes: 18% [Normal: 20-40%]  LOW

IMPRESSION: Microcytic hypochromic anemia with leukocytosis.`,
      interpretation: `📋 What Your Blood Test Means (Simple Explanation)

🔴 Key Findings:
• Your hemoglobin is LOW (11.2) — This means you may have anemia (low blood count). You might feel tired, weak, or short of breath.
• Your red blood cells are SMALL and PALE — This pattern is called "iron deficiency anemia", often caused by low iron in your diet or blood loss.
• Your white blood cells are slightly HIGH — This could mean your body is fighting an infection or inflammation.

✅ What's Normal:
• Your platelets are fine — blood clotting should be normal.

💡 What You Should Do:
• See your doctor about iron supplements or dietary changes (eat more spinach, red meat, beans).
• Get tested for the cause of anemia (iron levels, B12, folate).
• The slightly high white cells may need follow-up if you have fever or infection symptoms.

⚠️ This is not a medical diagnosis. Please consult your doctor.`
    },
    {
      title: 'Chest X-Ray Report',
      reportType: 'radiology',
      originalText: `RADIOLOGY REPORT - CHEST X-RAY
Patient: Jane Smith | Age: 38 | Date: 2024-01-20
Referring Doctor: Dr. Kumar

CLINICAL INDICATION: Persistent cough, mild fever for 2 weeks.

TECHNIQUE: PA and lateral views of the chest.

FINDINGS:
- Lungs: Patchy consolidation noted in the right lower lobe. 
- Heart: Cardiac silhouette is normal in size.
- Mediastinum: No widening observed.
- Pleura: No pleural effusion or pneumothorax.
- Bones: Ribs and visible bony structures appear intact.
- Diaphragm: Both hemidiaphragms are well-defined.

IMPRESSION:
Right lower lobe pneumonia. Clinical correlation recommended.
Follow-up chest X-ray after treatment advised.

Radiologist: Dr. Priya Sharma, MD Radiology`,
      interpretation: `📋 What Your Chest X-Ray Means (Simple Explanation)

🔴 Main Finding:
• There is a patch in the lower right part of your lung — This is called "pneumonia" (a lung infection). It explains your cough and fever.

✅ Good News:
• Your heart size is normal — no heart problems seen.
• No fluid around the lungs — that's a good sign.
• No collapsed lung detected.
• Your bones look healthy.

💡 What You Should Do:
• Your doctor will likely prescribe antibiotics for the pneumonia.
• Rest, drink plenty of fluids, and complete the full course of medication.
• A follow-up X-ray after treatment will confirm the infection has cleared.
• If you develop difficulty breathing or high fever, go to the emergency room.

⚠️ This is not a medical diagnosis. Please consult your doctor.`
    },
    {
      title: 'Lipid Profile Test',
      reportType: 'blood-test',
      originalText: `LIPID PROFILE REPORT
Patient: Robert Johnson | Age: 52 | Date: 2024-02-01
Fasting: Yes (12 hours)

TEST RESULTS:
Total Cholesterol: 245 mg/dL [Desirable: <200]  *** HIGH ***
LDL Cholesterol: 165 mg/dL [Optimal: <100]  *** HIGH ***
HDL Cholesterol: 38 mg/dL [Normal: >40 men]  *** LOW ***
Triglycerides: 210 mg/dL [Normal: <150]  *** HIGH ***
VLDL: 42 mg/dL [Normal: 2-30]  *** HIGH ***
Total Cholesterol/HDL Ratio: 6.4 [Desirable: <5]  *** HIGH ***

IMPRESSION: Dyslipidemia. Increased cardiovascular risk. Lifestyle modification and medical management advised.`,
      interpretation: `📋 What Your Cholesterol Test Means (Simple Explanation)

🔴 Key Findings — Your Heart Risk is Elevated:
• Total Cholesterol is HIGH (245) — Think of cholesterol like fat in your blood. Too much can clog your arteries.
• Bad Cholesterol (LDL) is HIGH (165) — LDL is the "bad" type that sticks to artery walls. Yours is too high.
• Good Cholesterol (HDL) is LOW (38) — HDL is the "good" type that cleans arteries. Yours needs to go up.
• Triglycerides are HIGH (210) — These are blood fats linked to diet. High levels increase heart disease risk.

⚠️ What This Means:
• You have a higher-than-normal risk of heart disease and stroke.
• This does NOT mean you will have a heart attack — it means you need to take action now.

💡 What You Should Do:
• Diet: Reduce fried foods, red meat, butter. Eat more fish, nuts, vegetables, oats.
• Exercise: 30 minutes of walking daily can raise your good cholesterol.
• Your doctor may prescribe statins (cholesterol-lowering medication).
• Quit smoking if you smoke — it lowers good cholesterol.
• Recheck in 3 months after lifestyle changes.

⚠️ This is not a medical diagnosis. Please consult your doctor.`
    },
    {
      title: 'Thyroid Function Test (TFT)',
      reportType: 'pathology',
      originalText: `THYROID FUNCTION TEST
Patient: Mary Wilson | Age: 34 | Date: 2024-02-10

TEST RESULTS:
TSH (Thyroid Stimulating Hormone): 8.5 mIU/L [Normal: 0.4-4.0]  *** HIGH ***
Free T4 (Thyroxine): 0.6 ng/dL [Normal: 0.8-1.8]  *** LOW ***
Free T3 (Triiodothyronine): 2.1 pg/mL [Normal: 2.3-4.2]  *** LOW ***
Anti-TPO Antibodies: 145 IU/mL [Normal: <35]  *** HIGH ***

IMPRESSION: Primary hypothyroidism. Elevated Anti-TPO antibodies suggest Hashimoto's thyroiditis. Endocrinology referral recommended.`,
      interpretation: `📋 What Your Thyroid Test Means (Simple Explanation)

🦋 Your Thyroid is Underactive (Hypothyroidism):
• TSH is HIGH (8.5) — TSH is a signal your brain sends to your thyroid. When it's high, it means your brain is "shouting" at your thyroid to work harder because it's not producing enough hormones.
• T4 and T3 are LOW — These are the actual thyroid hormones. Low levels explain symptoms like fatigue, weight gain, feeling cold, and depression.

🔬 Hashimoto's Thyroiditis Detected:
• Your Anti-TPO antibodies are very HIGH — This means your immune system is mistakenly attacking your thyroid. This condition is called Hashimoto's thyroiditis and is the most common cause of hypothyroidism.

💡 Common Symptoms You May Have:
• Feeling tired all the time
• Weight gain without eating more
• Feeling cold when others don't
• Hair thinning or loss
• Depression or brain fog

💊 What You Should Do:
• Your doctor will likely prescribe Levothyroxine (thyroid hormone replacement).
• Take it every morning on an empty stomach.
• Regular blood tests every 6-12 months to monitor levels.
• See an endocrinologist (hormone specialist) for ongoing care.

⚠️ This is not a medical diagnosis. Please consult your doctor.`
    },
    {
      title: 'Blood Sugar / Diabetes Test (HbA1c)',
      reportType: 'blood-test',
      originalText: `DIABETES SCREENING REPORT
Patient: David Brown | Age: 48 | Date: 2024-02-15

TEST RESULTS:
Fasting Blood Glucose: 142 mg/dL [Normal: 70-100]  *** HIGH ***
Post-Prandial Glucose (2hr): 218 mg/dL [Normal: <140]  *** HIGH ***
HbA1c: 7.8% [Normal: <5.7% | Pre-diabetes: 5.7-6.4% | Diabetes: >6.5%]  *** DIABETIC RANGE ***
Fasting Insulin: 18 uIU/mL [Normal: 2-25]  NORMAL
C-Peptide: 2.1 ng/mL [Normal: 0.5-2.0]  BORDERLINE HIGH

IMPRESSION: Type 2 Diabetes Mellitus. HbA1c indicates poor glycemic control over past 3 months. Diabetologist referral and lifestyle modification strongly advised.`,
      interpretation: `📋 What Your Diabetes Test Means (Simple Explanation)

🔴 Diagnosis: Type 2 Diabetes
• Your fasting sugar is HIGH (142) — Normal is below 100. Yours is significantly elevated.
• Your HbA1c is 7.8% — This is the most important number. It shows your average blood sugar over the past 3 months. Above 6.5% means diabetes. Yours is 7.8% which means your diabetes needs better control.

📊 Understanding HbA1c:
• Below 5.7% = Normal ✅
• 5.7% - 6.4% = Pre-diabetes ⚠️
• Above 6.5% = Diabetes 🔴
• Your 7.8% = Diabetes, needs management

💡 What You Should Do:
• Diet: Avoid white rice, sugar, sweets, fruit juices. Eat more vegetables, whole grains, lean protein.
• Exercise: 30-45 minutes of walking daily significantly lowers blood sugar.
• Medication: Your doctor will likely start you on Metformin or other diabetes medication.
• Monitor: Check your blood sugar at home regularly.
• Target: Aim to get HbA1c below 7% with treatment.

⚠️ Uncontrolled diabetes can affect kidneys, eyes, nerves, and heart. Early treatment prevents complications.

⚠️ This is not a medical diagnosis. Please consult your doctor.`
    }
  ];

  for (const report of reports) {
    await prisma.report.create({
      data: {
        userId: admin.id,
        title: report.title,
        reportType: report.reportType,
        originalText: report.originalText,
        interpretation: report.interpretation
      }
    });
    console.log('Report created:', report.title);
  }

  console.log('\n✅ Seed complete!');
  console.log('📧 Admin Email: admin@mediexp.com');
  console.log('🔑 Admin Password: Admin@123');
}

main()
  .catch(e => { console.error(e); process.exit(1); })
  .finally(() => prisma.$disconnect());
