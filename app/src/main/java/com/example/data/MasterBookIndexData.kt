package com.example.data

object MasterBookIndexData {

    val subjects = listOf(
        SubjectEntity(
            subjectCode = "BSC101",
            subjectName = "Engineering Mathematics",
            description = "Matrices, Determinants, Straight Lines, Trigonometry, Differential & Integral Calculus (4 Credits • 100 Marks)",
            totalUnits = 5,
            completedUnits = 0,
            iconName = "calculate",
            colorHex = "#7C3AED",
            credits = 4,
            totalMarks = 100,
            courseCategory = "THEORY"
        ),
        SubjectEntity(
            subjectCode = "BSC102",
            subjectName = "Engineering Physics",
            description = "Units & Measurements, Properties of Matter, Heat & Gas Laws, Light, LASER, Sound & Modern Physics (4 Credits • 100 Marks)",
            totalUnits = 5,
            completedUnits = 0,
            iconName = "bolt",
            colorHex = "#0284C7",
            credits = 4,
            totalMarks = 100,
            courseCategory = "THEORY"
        ),
        SubjectEntity(
            subjectCode = "BSC103",
            subjectName = "Engineering Chemistry",
            description = "Atomic Structure, Electrochemistry & Batteries, Metals & Alloys, Non-Metallic Materials & Environment (4 Credits • 100 Marks)",
            totalUnits = 5,
            completedUnits = 0,
            iconName = "science",
            colorHex = "#EA580C",
            credits = 4,
            totalMarks = 100,
            courseCategory = "THEORY"
        ),
        SubjectEntity(
            subjectCode = "ECE101",
            subjectName = "Electronic Components & Devices",
            description = "Resistors, Inductors, Capacitors, CRO, Soldering, PN/Zener Diodes, Rectifiers, BJT, MOSFET, SCR, Opto-Devices & Sensors (4 Credits • 100 Marks)",
            totalUnits = 4,
            completedUnits = 0,
            iconName = "memory",
            colorHex = "#0D9488",
            credits = 4,
            totalMarks = 100,
            courseCategory = "THEORY"
        )
    )

    val units = listOf(
        // BSC101 Units (PDF pp. 8, 13-21)
        UnitEntity("u_bsc101_1", "BSC101", 1, "Matrices & Determinants", "Types of matrices, Algebra (add/sub/scalar/multiply), Transpose, Symmetric/Skew-symmetric, Singular/Non-singular, Minors, Cofactors, Adjoint, Inverse (2x2 & 3x3), Cramer's Rule, 2x2 Eigenvalues.", 13, "7"),
        UnitEntity("u_bsc101_2", "BSC101", 2, "Straight Lines", "Slope (gradient), collinearity, parallel/perpendicular conditions, Slope-Intercept, Point-Slope, Two-Point, Double-Intercept, Normal & General forms, angle between lines, perpendicular distance.", 15, "9"),
        UnitEntity("u_bsc101_3", "BSC101", 3, "Trigonometry", "Degree & Radian conversion, ASTC Quadrant rule, allied angles, compound angles, multiple angles (2A, 3A), C-D & Product-to-Sum formulas.", 16, "10"),
        UnitEntity("u_bsc101_4", "BSC101", 4, "Differential Calculus", "First principle, 14 standard derivatives, Product/Quotient/Chain rules, successive differentiation (y_n), Tangent/Normal, Velocity/Acceleration, Local Maxima & Minima.", 19, "13"),
        UnitEntity("u_bsc101_5", "BSC101", 5, "Integral Calculus", "Indefinite integration, 12 standard integrals, Substitution, LIATE Integration by Parts, Definite Integrals, Area under curves (y^2=4ax), Volume of revolution.", 21, "15"),

        // BSC102 Units (PDF pp. 8, 29-31)
        UnitEntity("u_bsc102_1", "BSC102", 1, "Units & Measurements", "Physical quantities, CGS/MKS/SI 7 base + 2 supplementary units, Vernier Calipers, Micrometer Screw Gauge & Spherometer LC, Absolute/Relative/Percentage errors, significant figures.", 29, "23"),
        UnitEntity("u_bsc102_2", "BSC102", 2, "Properties of Matter", "Hooke's law, Stress-Strain curve, Young's/Bulk/Rigidity modulus (9/Y = 3/eta + 1/K), Surface tension, capillary rise, Viscosity, Newton's law, Reynolds number, Stokes' law.", 29, "23"),
        UnitEntity("u_bsc102_3", "BSC102", 3, "Heat & Gas Laws", "Conduction/Convection/Radiation, Thermal conductivity k, alpha:beta:gamma = 1:2:3, Boyle's/Charles'/Gay-Lussac's laws, PV=nRT, Mayer's relation Cp - Cv = R.", 30, "24"),
        UnitEntity("u_bsc102_4", "BSC102", 4, "Light, LASER & Sound", "Snell's law, TIR, Dispersion, Diffraction, Polarization, Interference, LASER (He-Ne 632.8 nm), Sound waves (v = n*lambda), Resonance tube end-correction.", 30, "24"),
        UnitEntity("u_bsc102_5", "BSC102", 5, "Modern Physics", "Planck's photon energy E = hf, Einstein's photoelectric equation, work function, Coolidge X-ray tube, minimum wavelength lambda_min = hc/(eV).", 31, "25"),

        // BSC103 Units (PDF pp. 8, 33-34)
        UnitEntity("u_bsc103_1", "BSC103", 1, "Atomic Structure & Bonding", "Electron/Proton/Neutron, Z & A, Isotopes/Isobars, Aufbau principle, Cr(24), Cu(29) & Cu2+ exceptions, Hund's rule, Ionic vs Covalent bonding.", 33, "27"),
        UnitEntity("u_bsc103_2", "BSC103", 2, "Electrochemistry & Batteries", "Arrhenius ionization, Faraday's 1st & 2nd laws (W = ZIt, Z = E/96500), CuSO4 electrolysis, Primary Dry Cell vs Secondary Lead-Acid Battery.", 33, "27"),
        UnitEntity("u_bsc103_3", "BSC103", 3, "Metals & Alloys", "Mineral/Ore/Gangue/Flux/Slag, Metallurgy stages (Concentration, Roasting/Calcination, Reduction, Refining), Duralumin, Gun Metal, German Silver, Monel, Alnico, Wood's, Babbitt.", 34, "28"),
        UnitEntity("u_bsc103_4", "BSC103", 4, "Non-Metallic Materials", "Thermoplastics (Polyethylene) vs Thermosetting (Bakelite), Vulcanization of Rubber (110-140 C, 3-5% S), Glass wool & Asbestos thermal insulators.", 34, "28"),
        UnitEntity("u_bsc103_5", "BSC103", 5, "Environmental Effects", "Air pollutants (CO, SO2, NOx, PM2.5/PM10), Ozone depletion (CFCs), Water BOD vs COD (COD > BOD), E-waste heavy metals & 3Rs.", 34, "28"),

        // ECE101 Units (PDF pp. 9, 37-39)
        UnitEntity("u_ece101_1", "ECE101", 1, "Basics of Electronic Components", "Resistors (R=rho*L/A, Carbon/Wirewound/LDR/Thermistor, 4-band color code), Inductors, Capacitors (C=eps*A/d), Multimeter, LCR, CRO, RPS, Soldering (300-350 C), ESD & Semiconductors.", 37, "31"),
        UnitEntity("u_ece101_2", "ECE101", 2, "Semiconductor Devices", "PN junction diode (0.7V Si, 0.3V Ge), Zener (<6V) vs Avalanche (>6V), HWR/Center-tap/Bridge Rectifiers & C-filter, BJT CE curves (beta, cutoff/sat/active, thermal runaway), MOSFET & SCR.", 38, "32"),
        UnitEntity("u_ece101_3", "ECE101", 3, "Opto-Electronic Devices", "LED current limiting R=(Vcc-Vf)/If, LDR (CdS), Photodiode (reverse-bias fast response) vs Phototransistor (beta gain).", 39, "33"),
        UnitEntity("u_ece101_4", "ECE101", 4, "Sensors & Actuators", "Passive vs Active sensors (RTD, Thermocouple, Strain Gauge, Piezoelectric), Relays, DC Motor, Stepper & Servo motors.", 39, "33")
    )

    val diagrams = listOf(
        DiagramEntity("diag_line_intercept", "BSC101", 2, "Fig 2.1", "Double Intercept Line Plot", "Visualizes line x/a + y/b = 1 cutting X-axis at (a,0) and Y-axis at (0,b).", "X-intercept a, Y-intercept b, Slope m = -b/a", "DOUBLE_INTERCEPT", 16, "10"),
        DiagramEntity("diag_trig_astc", "BSC101", 3, "Fig 2.1", "ASTC Quadrant Unit Circle", "All-Sin-Tan-Cos sign rules across 4 quadrants with interactive angle slider.", "Q1 All+, Q2 Sin/Csc+, Q3 Tan/Cot+, Q4 Cos/Sec+", "ASTC_CIRCLE", 17, "11"),
        DiagramEntity("diag_calc_maxmin", "BSC101", 4, "Fig 3.1", "Local Maxima, Minima & Parabolic Area", "Shows f'(x)=0 turning points (f''<0 max, f''>0 min) and bounded area y^2 = 4ax up to latus rectum.", "Local Max, Local Min, dy/dx=0, Area 8a^2/3", "MAX_MIN_AREA", 20, "14"),
        DiagramEntity("diag_math_pyq_bar", "BSC101", 1, "Fig 4.1", "BSC101 PYQ Marks Distribution (2024 vs 2025)", "Total marks offered (incl. choices) in JUT 2024 vs 2025 NEP papers from Fig 4.1.", "U1: 18/21.5M, U2: 21.5/21.5M, U3: 19.5/21.5M, U4: 21.5/19.5M, U5: 19.5/19.5M", "MATH_WEIGHTAGE", 23, "17"),
        DiagramEntity("diag_stress_strain", "BSC102", 2, "Fig 5.1", "Ductile Metal Stress-Strain Curve", "Elastic proportionality region, Yield Point, Ultimate Tensile Strength, and Fracture Point.", "Proportional Limit, Elastic Limit, Yield Point, UTS, Fracture", "STRESS_STRAIN", 29, "23"),
        DiagramEntity("diag_laser_xray", "BSC102", 4, "Fig 5.2", "He-Ne LASER & Coolidge X-Ray Tube", "Population inversion mirrors (632.8 nm) and Coolidge hot filament/tungsten target tube.", "He-Ne 10:1 tube, Reflecting/Partial Mirrors, Cathode, Tungsten Target", "LASER_XRAY", 31, "25"),
        DiagramEntity("diag_electrochem", "BSC103", 2, "Fig 6.1", "CuSO4 Electrolysis & Lead-Acid Battery", "Cu anode/cathode ion migration and Pb/PbO2 electrodes in H2SO4 electrolyte.", "Anode Oxidation, Cathode Reduction, Pb/PbO2, H2SO4", "ELECTROCHEM", 34, "28"),
        DiagramEntity("diag_resistor_code", "ECE101", 1, "Interactive Tool", "4-Band Resistor Color Code Calculator", "Interactive resistor band selector computing resistance, multiplier, and tolerance live.", "Band 1, Band 2, Multiplier, Tolerance (+/-5% Gold, +/-10% Silver, +/-20% None)", "RESISTOR_CALC", 37, "31"),
        DiagramEntity("diag_diode_rectifier", "ECE101", 2, "Fig 7.1", "PN/Zener Diode V-I & Bridge Rectifier", "Forward knee (0.7V Si / 0.3V Ge), Zener reverse breakdown Vz, and Bridge Rectifier + C-Filter ripples.", "Cut-in 0.7V, Vz Breakdown, 4-Diode Bridge, C-Filter", "DIODE_RECTIFIER", 38, "32"),
        DiagramEntity("diag_bjt_ce", "ECE101", 2, "Fig 7.2", "BJT Common-Emitter Output Characteristics", "Collector current Ic vs Vce across base current steps showing Cutoff, Active, and Saturation regions.", "Active Region, Saturation, Cutoff, Base Current Ib", "BJT_CE_CURVE", 38, "32")
    )

    val studyPlans = listOf(
        // 30-Day Master Plan (PDF p. 47 / Book p. 41)
        StudyPlanEntity("p30_1", "30_DAY", 1, "Week 1: Foundations & Core Scoring Units (Days 1-7)", "BSC101", "• Maths: Unit 1 Matrices & Determinants + Unit 2 Straight Lines\n• Physics: Unit 1 Units, Measurements, Vernier/Screw Gauge & Errors\n• Chem: Unit 1 Atomic Structure (Aufbau, Cr/Cu exceptions)\n• ECE101: Unit 1 Resistors (Color Code), Inductors, Capacitors & CRO", 47, "41"),
        StudyPlanEntity("p30_2", "30_DAY", 8, "Week 2: High-Weightage Mechanics, Electrochem & Semiconductors (Days 8-14)", "ECE101", "• Maths: Unit 3 Trigonometry (ASTC, Compound & 2A/3A Formulas)\n• Physics: Unit 2 Properties of Matter (Elasticity, Stress-Strain, Viscosity)\n• Chem: Unit 2 Electrochemistry (Faraday's Laws, Lead-Acid Battery)\n• ECE101: Unit 2 PN/Zener Diodes & Bridge Rectifier + C-Filter", 47, "41"),
        StudyPlanEntity("p30_3", "30_DAY", 15, "Week 3: Calculus, Modern Physics, Opto & Sensors (Days 15-21)", "BSC101", "• Maths: Unit 4 Differential Calculus (14 Derivatives, Maxima/Minima)\n• Physics: Unit 3 Heat/Gas Laws & Unit 4 Light/He-Ne LASER/Sound\n• Chem: Unit 3 Metallurgy/Alloys & Unit 4 Polymers/Vulcanization\n• ECE101: Unit 2 BJT/MOSFET/SCR + Unit 3 LED/LDR & Unit 4 Sensors", 47, "41"),
        StudyPlanEntity("p30_4", "30_DAY", 22, "Week 4: Integral Calculus, PYQs & Mock Exams (Days 22-30)", "BSC101", "• Maths: Unit 5 Integral Calculus (LIATE, Definite & Area y^2=4ax)\n• Physics: Unit 5 Photoelectric Effect & Coolidge X-Ray + Numericals\n• Chem: Unit 5 BOD/COD & E-Waste 3Rs\n• Practice 2024 & 2025 JUT PYQs + Practical Viva Bank", 47, "41"),

        // 15-Day Exam Sprint (PDF p. 47 / Book p. 41)
        StudyPlanEntity("p15_1", "15_DAY", 1, "Days 1-5: High-Yield Units & Numericals", "BSC101", "• Solve BSC101 Unit 1 (Cramer/Eigenvalues) + Unit 4/5 Derivatives & Integrals\n• Practice ECE101 Rectifier table & Resistor color code", 47, "41"),
        StudyPlanEntity("p15_2", "15_DAY", 6, "Days 6-10: Diagrams, Physics & Chemistry Core", "BSC102", "• Draw & memorize Stress-Strain, He-Ne LASER, X-Ray, Lead-Acid, PN/BJT CE diagrams\n• Solve Faraday's Law & Thermal Conductivity k numericals", 47, "41"),
        StudyPlanEntity("p15_3", "15_DAY", 11, "Days 11-15: Full PYQ Timed Papers & Revision", "ECE101", "• Attempt 2025 & 2024 full 70-mark papers under 3-hr simulation\n• Revise Ch 10 Quick Formula Master Sheet", 47, "41"),

        // 7-Day Final Countdown (PDF p. 47 / Book p. 41)
        StudyPlanEntity("p7_1", "7_DAY", 1, "Day 1: BSC101 Matrices, Lines & Trig Drill", "BSC101", "Revise 2x2/3x3 inverse, Cramer's rule, line equations, ASTC & 2A/3A formulas.", 47, "41"),
        StudyPlanEntity("p7_2", "7_DAY", 2, "Day 2: BSC101 Calculus Marathon", "BSC101", "Master all 14 derivatives, 12 integrals, maxima/minima & 2025/2024 Math PYQs.", 47, "41"),
        StudyPlanEntity("p7_3", "7_DAY", 3, "Day 3: BSC102 Physics Full Revision", "BSC102", "Vernier/Screw gauge LC, Stress-Strain, Mayer's relation, LASER/X-ray & 2024/2025 PYQs.", 47, "41"),
        StudyPlanEntity("p7_4", "7_DAY", 4, "Day 4: BSC103 Chemistry Rapid Fire", "BSC103", "Cr/Cu exceptions, Faraday's numericals, 7 Alloys table, Bakelite, BOD vs COD.", 47, "41"),
        StudyPlanEntity("p7_5", "7_DAY", 5, "Day 5: ECE101 Devices & Circuits", "ECE101", "Resistor bands, Diode/Zener, Rectifier comparison Table 7.1, BJT CE, MOSFET, SCR, Opto.", 47, "41"),
        StudyPlanEntity("p7_6", "7_DAY", 6, "Day 6: Formula Vault & Diagram Redraw", "ECE101", "Redraw all 8 textbook figures cleanly with labels from Chapter 10 Master Sheet.", 47, "41"),
        StudyPlanEntity("p7_7", "7_DAY", 7, "Day 7: Light Recall & Exam Readiness", "BSC101", "Review Mistake Book SRS queue, 70-mark exam strategy (Q1 + 4 best from Q2-Q7), rest early.", 47, "41")
    )

    // Complete 49-Page Document Index Verified Against JUT_Diploma_ECE_Sem1_Master_Book_2026_27.pdf
    // Ground truth: 37 content pages + 12 blank/header-only spacer pages (2, 6, 9, 11, 12, 18, 22, 28, 36, 44, 46, 48).
    val sourcePages = listOf(
        SourcePageEntity(1, "Cover", "Title Page", "ALL", "Front Matter", "JUT Diploma ECE Semester 1 Complete Master Reference Book (2026-27) — XIPT Namkum", "Cover", VerificationStatus.VERIFIED),
        SourcePageEntity(2, "Page 2", "Chapter 0 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(3, "i", "TOC (1/3)", "ALL", "Contents", "Table of Contents Part 1: Chapters 1 to 3 (Syllabus & BSC101 Algebra, Lines, Trig, Calculus)", "Index", VerificationStatus.VERIFIED),
        SourcePageEntity(4, "ii", "TOC (2/3)", "ALL", "Contents", "Table of Contents Part 2: Chapters 4 to 8 (Math PYQs, Physics, Chemistry, ECE101, Labs)", "Index", VerificationStatus.VERIFIED),
        SourcePageEntity(5, "iii", "TOC (3/3)", "ALL", "Contents", "Table of Contents Part 3: Chapters 9 to 12 (Viva Bank, Formula Sheet, Study Plan, Resources)", "Index", VerificationStatus.VERIFIED),
        SourcePageEntity(6, "iv", "Chapter 0 Blank", "ALL", "Blank", "Intentional blank spacer page before Chapter 1 (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(7, "1", "Chapter 1", "ALL", "Scheme & SEE Start", "Table 1.1 Official JUT NEP-2024 Course Structure (4 Theory 400M + 6 Labs 300M + Audit AUC101P = 21 Credits, 700M) & SEE Exam Duration/Pass Rules.", "Table & Rules", VerificationStatus.VERIFIED),
        SourcePageEntity(8, "2", "Chapter 1", "ALL", "Exam Pattern", "Section 1.2 SEE Paper Structure: Q1 Compulsory (7x2=14M), Q2-Q6 Descriptive (14M each, 7+7), Q7 Short Notes (Any 4 of 5 = 14M).", "Exam Rules", VerificationStatus.VERIFIED),
        SourcePageEntity(9, "Page 3", "Chapter 1 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(10, "4", "Chapter 1", "ALL", "Unit-Wise Syllabus", "Section 1.3 Official NEP-2024 Unit-Wise Syllabus Table: BSC101 (U1-5), BSC102 (U1-5), BSC103 (U1-5), ECE101 (U1-4).", "Syllabus Table", VerificationStatus.PARTIAL_SOURCE, "Bottom margin visually clips ECE101 Unit 3-4 lines on page 10; full Unit 3-4 topics verified in OCR and Chapter 7 (PDF p.39)."),
        SourcePageEntity(11, "Page 5", "Chapter 1 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(12, "Page 6", "Chapter 1 Blank", "ALL", "Blank", "Intentional blank spacer page before Chapter 2 (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(13, "7", "Chapter 2", "BSC101", "Unit 1", "Matrices & Determinants: Types, Matrix Algebra, Properties (|kA|=k^n|A|, (AB)^T=B^T A^T).", "Theory & Formulas", VerificationStatus.VERIFIED),
        SourcePageEntity(14, "8", "Chapter 2", "BSC101", "Unit 1", "Minors, Cofactors, Adjoint, Inverse (2x2 & 3x3), Cramer's Rule, 2x2 Eigenvalues & Solved Ex 1-2.", "Examples & Rules", VerificationStatus.VERIFIED),
        SourcePageEntity(15, "9", "Chapter 2", "BSC101", "Unit 1 & 2", "Unit 1 Eigenvalue Ex 3 & Exercises + Straight Lines (Slope, 8 Forms, Parallel/Perp Solved Ex 1).", "Theory & Examples", VerificationStatus.VERIFIED),
        SourcePageEntity(16, "10", "Chapter 2", "BSC101", "Unit 2 & 3", "Unit 2 Ex 2 & Exercises + Fig 2.1 ASTC & Double Intercept Plot + Trigonometry Radian & Compound Angles.", "Diagram & Formulas", VerificationStatus.VERIFIED),
        SourcePageEntity(17, "11", "Chapter 2", "BSC101", "Unit 3", "Multiple Angles (2A, 3A), C-D & Product-to-Sum Formulas, Solved Ex 1-2 & 3 Exercises.", "Formulas & Exercises", VerificationStatus.VERIFIED),
        SourcePageEntity(18, "Page 12", "Chapter 2 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(19, "13", "Chapter 3", "BSC101", "Unit 4", "Differential Calculus: First Principle, 14 Standard Derivatives Table, Product/Quotient/Chain/Successive Rules.", "Formula Table", VerificationStatus.VERIFIED),
        SourcePageEntity(20, "14", "Chapter 3", "BSC101", "Unit 4", "Tangents/Normals, Rate Measure, Fig 3.1 Maxima/Minima & Area, Solved Ex 1-3 + 2 Exercises.", "Diagram & Solved", VerificationStatus.VERIFIED),
        SourcePageEntity(21, "15", "Chapter 3", "BSC101", "Unit 5", "Integral Calculus: 12 Standard Integrals Table, Substitution, LIATE, Definite, Area & Volume, Solved Ex 1-3 + 2 Exercises.", "Formula Table & Solved", VerificationStatus.VERIFIED),
        SourcePageEntity(22, "Page 16", "Chapter 3 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(23, "17", "Chapter 4", "BSC101", "PYQ Index", "BSC101 2022-2026 Availability Table (2026 Not Yet Held), Fig 4.1 2024 vs 2025 Marks Chart, and 2025 Paper Start.", "PYQ Table & Chart", VerificationStatus.VERIFIED),
        SourcePageEntity(24, "18", "Chapter 4", "BSC101", "2025 PYQ", "2025 BSC101 Q1(i)-(vii) MCQs & Q2-Q3 Solutions. Explicit book note: Q1(i) has print typo in options (exact solved x=2, y=9).", "PYQ & Solutions", VerificationStatus.TYPO_FLAGGED, "Original 2025 JUT paper Q1(i) has print typo in MCQ options; exact solved values x=2, y=9 verified."),
        SourcePageEntity(25, "19", "Chapter 4", "BSC101", "2025 & 2024 PYQ", "2025 Q4-Q7 Solutions + 2024 NEP-2024 BSC101 Q1(i)-(vii) & Q2 Solutions.", "PYQ & Solutions", VerificationStatus.VERIFIED),
        SourcePageEntity(26, "20", "Chapter 4", "BSC101", "2024, 2023 & Model", "2024 Q3-Q6 Solutions + 2023 AEC01 Partial PYQs (AP/GP removed in NEP), Repeated Qs box & AI Model Q1 start.", "PYQ & Model Paper", VerificationStatus.PARTIAL_SOURCE, "2022 Pre-NEP 101 archived link-only; 2023 AEC01 partial."),
        SourcePageEntity(27, "21", "Chapter 4", "BSC101", "AI Model Paper", "AI-Generated BSC101 Model Practice Paper Q2-Q6 + Answers.", "AI Practice Paper", VerificationStatus.VERIFIED),
        SourcePageEntity(28, "Page 22", "Chapter 4 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(29, "23", "Chapter 5", "BSC102", "Unit 1 & 2", "Engineering Physics: SI Units, Vernier/Screw/Spherometer LC, Errors, Sig Figs, Elasticity Moduli (9/Y=3/eta+1/K).", "Theory & Solved", VerificationStatus.VERIFIED),
        SourcePageEntity(30, "24", "Chapter 5", "BSC102", "Unit 2, 3 & 4", "Fig 5.1 Stress-Strain Curve, Surface Tension, Stokes' Law, Heat Transfer, Gas Laws, Mayer's Relation & Snell's Law.", "Diagram & Formulas", VerificationStatus.VERIFIED),
        SourcePageEntity(31, "25", "Chapter 5", "BSC102", "Unit 4, 5 & PYQ", "Fig 5.2 He-Ne LASER & Coolidge X-Ray Tube, Photoelectric Effect, Physics 2025 & 2024 MCQs & Numericals (k=1250 W/mK).", "Diagram & PYQ", VerificationStatus.VERIFIED),
        SourcePageEntity(32, "26", "Chapter 5", "BSC102", "2022 Pre-NEP Note", "2022 Pre-NEP Physics-I (103) partial Scribd note; 2026 regular paper pending.", "PYQ Availability Note", VerificationStatus.PARTIAL_SOURCE),
        SourcePageEntity(33, "27", "Chapter 6", "BSC103", "Unit 1 & 2", "Chemistry: Aufbau, Cr/Cu/Cu2+ exceptions, Hund's rule, Faraday's 1st/2nd Laws + Solved Cu Numerical (W=1.184g).", "Theory & Solved", VerificationStatus.VERIFIED),
        SourcePageEntity(34, "28", "Chapter 6", "BSC103", "Unit 2-5", "Fig 6.1 CuSO4 & Lead-Acid, Metallurgy, 7 Alloys Table (German Silver Cu50/Zn30/Ni20), Bakelite, Vulcanization, BOD/COD, E-waste.", "Tables & Diagram", VerificationStatus.VERIFIED),
        SourcePageEntity(35, "29", "Chapter 6", "BSC103", "PYQs & Model", "Chemistry 2025 MCQs (7), 2024 MCQs (7), and 3 AI-Generated Model Questions.", "PYQ & AI Practice", VerificationStatus.VERIFIED),
        SourcePageEntity(36, "Page 30", "Chapter 6 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(37, "31", "Chapter 7", "ECE101", "Unit 1", "ECE101 Basics: R/L/C formulas, 4-Band Color Code (incl. No band +/-20%) + Solved 27k +/-5%, CRO, Soldering, ESD.", "Theory & Solved", VerificationStatus.VERIFIED),
        SourcePageEntity(38, "32", "Chapter 7", "ECE101", "Unit 2", "PN/Zener Diodes, Fig 7.1 V-I & Bridge C-Filter, Table 7.1 Rectifiers, BJT CE, MOSFET vs BJT.", "Diagrams & Table", VerificationStatus.VERIFIED),
        SourcePageEntity(39, "33", "Chapter 7", "ECE101", "Unit 2-4 & PYQ", "SCR, Fig 7.2 BJT CE Curves, Opto-Electronics (LED/LDR/Photodiode), Sensors/Actuators, and 2025 ECE101 PYQ Start.", "Diagram & Theory", VerificationStatus.VERIFIED),
        SourcePageEntity(40, "34", "Chapter 7", "ECE101", "2025 PYQ & Model", "2025 ECE101 Q1(i)-(vii) MCQs + Q2-Q6(b) Solution Guide + 3 AI-Generated Model Questions.", "PYQ Solutions & AI Model", VerificationStatus.VERIFIED),
        SourcePageEntity(41, "35", "Chapter 8", "LABS", "BSC102P/103P/ECE101P", "Lab Manual Part 1: BSC102P Physics (5 Exps), BSC103P Chem (4 Exps), ECE101P Exp 1.", "Lab Manual", VerificationStatus.VERIFIED),
        SourcePageEntity(42, "36", "Chapter 8", "LABS", "ECE101P/BSC104P/CSE", "Lab Manual Part 2: ECE101P Exp 2-5 + BSC104P Comm Skills, CSE101P IT Skills (U1-5), CSE103P Engg Graphics/CAD.", "Lab Manual", VerificationStatus.VERIFIED),
        SourcePageEntity(43, "37", "Chapter 9", "ALL", "Viva Bank", "Comprehensive Viva Question Bank: 14 Verified Q&As across 5 groups (Maths, Physics, Chemistry, ECE101 & Labs).", "Viva Bank", VerificationStatus.VERIFIED),
        SourcePageEntity(44, "Page 38", "Chapter 9 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(45, "39", "Chapter 10", "ALL", "Quick Revision", "Master Formula & Concept Quick Revision Sheet across Maths, Physics, Chemistry & ECE101.", "Formula Master Sheet", VerificationStatus.VERIFIED),
        SourcePageEntity(46, "Page 40", "Chapter 10 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(47, "41", "Chapter 11", "ALL", "Study Plan", "Strategic Study Plans: 30-Day Master Plan, 15-Day Exam Sprint, and 7-Day Final Countdown.", "Study Plan", VerificationStatus.VERIFIED),
        SourcePageEntity(48, "Page 42", "Chapter 11 Blank", "ALL", "Blank", "Intentional blank spacer page (header/footer only).", "Blank", VerificationStatus.BLANK_PAGE),
        SourcePageEntity(49, "43", "Chapter 12", "ALL", "Resources", "Recommended Textbooks (B.S. Grewal, Gaur & Gupta, Jain & Jain, V.K. Mehta) & Verified Portals (NPTEL, JUT, Khan Academy).", "Bibliography & Links", VerificationStatus.VERIFIED)
    )
}
