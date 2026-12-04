package com.example.data

object MasterBookScienceData {

    val chapters = listOf(
        // BSC102 Engineering Physics (PDF pp. 29-31)
        ChapterEntity("p1_u1", "BSC102", 1, "Units & Measurements", "SI 7 base units, Vernier/Screw Gauge/Spherometer LC, errors & significant figures.", false, 29, "23"),
        ChapterEntity("p1_u2", "BSC102", 2, "Properties of Matter", "Hooke's law, Stress-Strain curve, Young's/Bulk/Rigidity moduli, surface tension, viscosity & Stokes' law.", false, 29, "23"),
        ChapterEntity("p1_u3", "BSC102", 3, "Heat & Gas Laws", "Conduction/Convection/Radiation, thermal conductivity k, thermal expansion & Mayer's Cp - Cv = R.", false, 30, "24"),
        ChapterEntity("p1_u4", "BSC102", 4, "Light, LASER & Sound", "Snell's law, TIR, interference/diffraction, He-Ne LASER (632.8 nm), sound & resonance tube.", false, 30, "24"),
        ChapterEntity("p1_u5", "BSC102", 5, "Modern Physics", "Planck's photon energy, Einstein photoelectric equation & Coolidge X-ray tube.", false, 31, "25"),

        // BSC103 Engineering Chemistry (PDF pp. 33-34)
        ChapterEntity("c1_u1", "BSC103", 1, "Atomic Structure & Bonding", "Z & A, isotopes/isobars, Aufbau rule with Cr(24)/Cu(29) exceptions, Hund's rule & bonding.", false, 33, "27"),
        ChapterEntity("c1_u2", "BSC103", 2, "Electrochemistry & Batteries", "Arrhenius theory, Faraday's 1st & 2nd laws, CuSO4 electrolysis, Dry Cell & Lead-Acid Battery.", false, 33, "27"),
        ChapterEntity("c1_u3", "BSC103", 3, "Metals & Alloys", "Metallurgy steps (roasting/calcination/smelting) & 7 engineering alloys including Wood's & German Silver.", false, 34, "28"),
        ChapterEntity("c1_u4", "BSC103", 4, "Non-Metallic Materials", "Thermoplastic vs Thermosetting (Bakelite), Vulcanization of rubber & thermal insulators.", false, 34, "28"),
        ChapterEntity("c1_u5", "BSC103", 5, "Environmental Effects", "Air pollutants, Ozone depletion by CFCs, BOD vs COD (COD > BOD) & E-waste 3Rs.", false, 34, "28")
    )

    val topics = listOf(
        TopicEntity("t_p1_1", "p1_u1", "BSC102", 1, "Precision Instruments & Errors", "Vernier LC = 0.01 cm, Screw Gauge LC = 0.01 mm, Percentage error.", 29, "23"),
        TopicEntity("t_p1_2", "p1_u2", "BSC102", 2, "Elasticity, Surface Tension & Viscosity", "Stress-Strain curve (Fig 5.1), 9/Y = 3/eta + 1/K, Capillary rise, Stokes' law.", 29, "23"),
        TopicEntity("t_p1_3", "p1_u3", "BSC102", 3, "Heat Transfer & Gas Laws", "Thermal conductivity k, alpha:beta:gamma=1:2:3, PV=nRT, Cp-Cv=R.", 30, "24"),
        TopicEntity("t_p1_4", "p1_u4", "BSC102", 4, "Optics, He-Ne LASER & Resonance", "Snell's law, Population inversion (He-Ne 632.8 nm), v = n*lambda.", 30, "24"),
        TopicEntity("t_p1_5", "p1_u5", "BSC102", 5, "Photoelectric Effect & X-Rays", "E=hf, Einstein photoelectric eq, Coolidge X-ray tube (Fig 5.2).", 31, "25"),
        TopicEntity("t_c1_1", "c1_u1", "BSC103", 1, "Aufbau Exceptions & Bonding", "Cr(24) 3d5 4s1, Cu(29) 3d10 4s1, Ionic vs Covalent bonds.", 33, "27"),
        TopicEntity("t_c1_2", "c1_u2", "BSC103", 2, "Faraday Laws & Lead-Acid Battery", "W = ZIt, Z = E/96500, Primary Dry cell vs Secondary Lead-Acid.", 33, "27"),
        TopicEntity("t_c1_3", "c1_u3", "BSC103", 3, "Metallurgy & 7 Alloys", "Duralumin, Gun Metal, German Silver (no Ag!), Monel, Alnico, Wood's, Babbitt.", 34, "28"),
        TopicEntity("t_c1_4", "c1_u4", "BSC103", 4, "Polymers & Rubber Vulcanization", "Polyethylene vs Bakelite, Rubber vulcanization (110-140 C, 3-5% S).", 34, "28"),
        TopicEntity("t_c1_5", "c1_u5", "BSC103", 5, "Pollution, BOD/COD & E-Waste", "CFCs & Ozone, COD > BOD, PCB heavy metals & Reduce-Reuse-Recycle.", 34, "28")
    )

    val lessons = listOf(
        LessonEntity(
            lessonId = "l_p1_u1_1",
            chapterId = "p1_u1",
            subjectCode = "BSC102",
            unitNumber = 1,
            topicId = "t_p1_1",
            title = "SI Units, Precision Instruments & Error Analysis",
            hinglishExplanation = "Engineering mein measurement ki accuracy sabse zaroori hai. Vernier Calipers 0.01 cm (0.1 mm) tak napta hai aur Micrometer Screw Gauge 0.01 mm tak! Percentage error batata hai reading kitni bhatak sakti hai.",
            dailyLifeExample = "Electronic PCB component ke pins ya motor shaft ka diameter Screw Gauge se check karna.",
            formalDefinition = "Least Count (LC) is the smallest measurement an instrument can resolve accurately. Vernier LC = 1 MSD - 1 VSD; Screw Gauge LC = Pitch / Number of Circular Scale Divisions.",
            formula = "LC_vernier = 0.01 cm | LC_screw = 0.01 mm | R_sphero = l^2/(6h) + h/2",
            workedExample = "Solved Ex (Book p.23): Wire diameter measured as 1.00 +/- 0.02 mm => % Error = (0.02 / 1.00) * 100 = 2%.",
            examTip = "Always memorize the 7 SI base units (m, kg, s, A, K, mol, cd) and 2 supplementary units (radian, steradian).",
            sourcePdfPage = 29,
            sourceBookPage = "23"
        ),
        LessonEntity(
            lessonId = "l_p1_u2_1",
            chapterId = "p1_u2",
            subjectCode = "BSC102",
            unitNumber = 2,
            topicId = "t_p1_2",
            title = "Elasticity, Stress-Strain Curve & Fluid Mechanics",
            hinglishExplanation = "Stress-Strain curve (Fig 5.1) dikhata hai ki metal wire par load badhane se woh pehle spring ki tarah wapas aata hai (Elastic region), phir permanently lamba hota hai (Yield/Plastic), aur UTS par toot jata hai (Fracture). Fluids mein Stokes' law batata hai ki viscous liquid mein girne wali ball par kitna drag lagta hai.",
            dailyLifeExample = "Steel bridge cables elastic limit ke andar kaam karte hain; glycerin mein chhoti ball dheere girti hai due to high viscosity.",
            formalDefinition = "Hooke's Law: Stress proportional to Strain within proportional limit. Moduli relation: 9/Y = 3/eta + 1/K. Stokes' drag F = 6 * pi * eta * r * v.",
            formula = "9/Y = 3/eta + 1/K   |   h = (2 T cos theta)/(r rho g)   |   F = 6 pi eta r v",
            workedExample = "Reynolds number Re < 2000 gives streamline (laminar) flow, whereas Re > 3000 gives turbulent flow.",
            examTip = "Draw and label Proportional Limit, Elastic Limit, Yield Point, UTS, and Fracture Point on Fig 5.1 cleanly!",
            diagramKey = "STRESS_STRAIN",
            sourcePdfPage = 29,
            sourceBookPage = "23"
        ),
        LessonEntity(
            lessonId = "l_p1_u4_1",
            chapterId = "p1_u4",
            subjectCode = "BSC102",
            unitNumber = 4,
            topicId = "t_p1_4",
            title = "He-Ne LASER, Sound & Modern Physics (X-Rays)",
            hinglishExplanation = "LASER (Light Amplification by Stimulated Emission of Radiation) tab banta hai jab upper energy level mein atoms ki sankhya zyada ho jaye — isse Population Inversion kehte hain! He-Ne LASER 10:1 gas ratio mein 632.8 nm red beam deta hai. Coolidge tube mein tez electrons tungsten target se takra kar X-rays nikalte hain.",
            dailyLifeExample = "Fiber-optic communication mein LASER light use hoti hai aur airport scanners/medical imaging mein Coolidge X-ray tube.",
            formalDefinition = "Einstein Photoelectric Equation: h*f = phi_0 + K_max = phi_0 + (1/2) m v_max^2. Minimum X-ray wavelength lambda_min = h*c / (e*V).",
            formula = "Q = k A (T1-T2) t / d   |   Cp - Cv = R   |   h*f = phi_0 + K_max   |   lambda_min = hc/(eV)",
            workedExample = "2025 PYQ Verified Numerical (Book p.25): Q=200 J, d=0.5 m, A=10^-4 m^2, dT=40 K, t=20 s => k = (200 * 0.5)/(10^-4 * 40 * 20) = 1250 W/(m*K).",
            examTip = "Note verified calculation k = 1250 W/(m*K)! Draw Fig 5.2 He-Ne mirrors & Coolidge tube cleanly.",
            diagramKey = "LASER_XRAY",
            sourcePdfPage = 31,
            sourceBookPage = "25"
        ),
        LessonEntity(
            lessonId = "l_c1_u1_1",
            chapterId = "c1_u1",
            subjectCode = "BSC103",
            unitNumber = 1,
            topicId = "t_c1_1",
            title = "Atomic Structure, Aufbau Exceptions & Bonding",
            hinglishExplanation = "Aufbau rule kehta hai electrons lowest energy orbital mein pehle bharo. Lekin Chromium Cr(24) aur Copper Cu(29) special hain — half-filled (3d5) aur full-filled (3d10) extra stable hote hain, isliye 4s ka 1 electron 3d mein jump kar jata hai!",
            dailyLifeExample = "Copper (Cu) PCB traces aur wires ka king hai kyunki uska 4s1 outermost free electron best conduction deta hai.",
            formalDefinition = "Cr(24): [Ar] 3d5 4s1 (half-filled stability). Cu(29): [Ar] 3d10 4s1 (fully-filled stability). Cu2+ loses 4s1 then one 3d => [Ar] 3d9.",
            formula = "Cr(24) = 1s2 2s2 2p6 3s2 3p6 3d5 4s1   |   Cu(29) = ...3d10 4s1",
            workedExample = "Hund's Rule: Electrons occupy degenerate orbitals singly with parallel spins before pairing up.",
            examTip = "Cr(24), Cu(29), and Cu2+ electronic configurations are JUT Chemistry's top repeat 2-mark questions!",
            sourcePdfPage = 33,
            sourceBookPage = "27"
        ),
        LessonEntity(
            lessonId = "l_c1_u2_1",
            chapterId = "c1_u2",
            subjectCode = "BSC103",
            unitNumber = 2,
            topicId = "t_c1_2",
            title = "Faraday's Laws of Electrolysis & Batteries",
            hinglishExplanation = "Electrolysis mein current pass karne par electrode par kitna metal deposit hoga, yeh Faraday ka First Law batata hai: W = Z * I * t. Rechargeable Lead-Acid battery mein Pb anode, PbO2 cathode aur H2SO4 electrolyte hota hai!",
            dailyLifeExample = "Inverter Lead-Acid battery aur remote mein lagne wala Dry Cell (Leclanche primary cell).",
            formalDefinition = "Faraday 1st Law: W = Z*I*t where Z = E / 96500. Faraday 2nd Law: W1/W2 = E1/E2. Lead-acid discharges both Pb & PbO2 into PbSO4 + H2O.",
            formula = "W = (E * I * t) / 96500   |   1 Faraday = 96500 C/mol",
            workedExample = "Solved Ex (Book p.27): Copper (E = 31.75) deposited by I = 2 A for t = 30 min (1800 s): W = (31.75 * 2 * 1800) / 96500 = 1.184 g.",
            examTip = "Convert minutes to seconds (t * 60) before substituting into W = (E*I*t)/96500!",
            diagramKey = "ELECTROCHEM",
            sourcePdfPage = 33,
            sourceBookPage = "27"
        ),
        LessonEntity(
            lessonId = "l_c1_u3_1",
            chapterId = "c1_u3",
            subjectCode = "BSC103",
            unitNumber = 3,
            topicId = "t_c1_3",
            title = "Alloys, Polymers (Bakelite), Vulcanization & BOD/COD",
            hinglishExplanation = "German Silver mein 0% silver hota hai (Cu+Zn+Ni)! Bakelite ek thermosetting polymer hai jo switchboards aur PCB insulators mein lagta hai kyunki garam karne par pighalta nahi. Water pollution mein COD hamesha BOD se bada hota hai (COD > BOD).",
            dailyLifeExample = "Electric fuse mein low-melting Wood's Metal (70 C) aur electrical plugs mein Bakelite use hota hai.",
            formalDefinition = "7 Core Alloys: Duralumin (Al+Cu+Mg+Mn), Gun Metal (Cu 88%+Sn 10%+Zn 2%), German Silver (Cu+Zn+Ni), Monel (Ni+Cu), Alnico (Al+Ni+Co+Fe), Wood's (Bi+Pb+Sn+Cd, 70C), Babbitt (Sn+Sb+Cu). Vulcanization heats raw rubber at 110-140 C with 3-5% Sulfur.",
            formula = "COD > BOD   |   Vulcanization: 110-140 C + 3-5% S",
            workedExample = "E-waste contains toxic Pb, Hg, Cd from PCBs and CRTs; managed via Reduce, Reuse, Recycle (3Rs).",
            examTip = "Remember: German Silver contains ZERO silver (trick MCQ in JUT 2024/2025)!",
            sourcePdfPage = 34,
            sourceBookPage = "28"
        )
    )

    val formulas = listOf(
        FormulaEntity("f_p1_1", "BSC102", 1, "Vernier & Screw Gauge Least Count", "LC_V = 1 MSD - 1 VSD = 0.01 cm | LC_S = Pitch / CSD = 0.01 mm", "MSD = Main Scale Div, VSD = Vernier Scale Div, CSD = Circular Scale Div", "cm / mm", "Vernier is 0.01 cm; Screw gauge is 10x finer (0.01 mm)!", false, 29, "23"),
        FormulaEntity("f_p1_2", "BSC102", 2, "Relation Between Elastic Moduli", "9/Y = 3/eta + 1/K", "Y = Young's, eta = Rigidity, K = Bulk modulus", "N/m^2 (Pascal)", "9 upon Y equals 3 upon eta plus 1 upon K.", false, 29, "23"),
        FormulaEntity("f_p1_3", "BSC102", 2, "Capillary Rise & Stokes' Law", "h = (2 T cos theta)/(r rho g)  |  F = 6 pi eta r v", "T = surface tension, eta = viscosity, r = radius, v = velocity", "m / Newton", "6 pi eta r v for sphere drag in fluid.", false, 30, "24"),
        FormulaEntity("f_p1_4", "BSC102", 3, "Thermal Conductivity & Mayer's Relation", "Q = k A (T1-T2) t / d  |  Cp - Cv = R  |  alpha:beta:gamma = 1:2:3", "k = thermal conductivity, R = universal gas constant", "W/(m*K) | J/(mol*K)", "Linear:Superficial:Cubical expansion = 1:2:3.", false, 30, "24"),
        FormulaEntity("f_p1_5", "BSC102", 5, "Photoelectric & X-Ray Minimum Wavelength", "h f = phi_0 + (1/2) m v_max^2  |  lambda_min = h c / (e V)", "h = 6.626e-34 J*s, phi_0 = work function, V = accelerating voltage", "Joule / meter", "More accelerating voltage V -> shorter minimum wavelength!", false, 31, "25"),
        FormulaEntity("f_c1_1", "BSC103", 2, "Faraday's First Law of Electrolysis", "W = Z I t = (E * I * t) / 96500", "W = mass deposited (g), E = equiv weight, I = current (A), t = time (s)", "gram (g)", "W equals E-I-T divided by 96500.", false, 33, "27")
    )

    val questions = listOf(
        // BSC102 Engineering Physics 2025 MCQs (PDF p. 31 / Book p. 25)
        QuestionEntity("q_bsc102_2025_1i", "BSC102", 1, "p1_u1", "Precision Measuring Instrument", "PYQ", "2025 Physics Q1(i): Which instrument is used to measure very small thickness (0.01 mm)?", "Meter scale", "Screw gauge", "Vernier calipers", "Spring balance", "Screw gauge", "Micrometer screw gauge has Least Count = 0.01 mm for fine wire/sheet thickness.", 2, "2025", false, 31, "25"),
        QuestionEntity("q_bsc102_2025_1ii", "BSC102", 1, "p1_u1", "Scalar vs Vector", "PYQ", "2025 Physics Q1(ii): Which of the following is a vector quantity?", "Mass", "Speed", "Acceleration", "Temperature", "Acceleration", "Acceleration has both magnitude and direction (a = dv/dt).", 2, "2025", false, 31, "25"),
        QuestionEntity("q_bsc102_2025_1iii", "BSC102", 1, "p1_u1", "Dimensional Formula", "PYQ", "2025 Physics Q1(iii): Dimensional formula of Force is:", "[MLT^-1]", "[ML^2T^-2]", "[MLT^-2]", "[M^0LT^-2]", "[MLT^-2]", "Force = mass * acceleration => [M][L T^-2] = [MLT^-2].", 2, "2025", false, 31, "25"),
        QuestionEntity("q_bsc102_2025_1iv", "BSC102", 2, "p1_u2", "Elasticity", "PYQ", "2025 Physics Q1(iv): Stress is directly proportional to strain within proportional limit — this is:", "Stokes' law", "Hooke's law", "Snell's law", "Boyle's law", "Hooke's law", "Hooke's law states Stress / Strain = E (modulus of elasticity) within proportional limit.", 2, "2025", false, 31, "25"),
        QuestionEntity("q_bsc102_2025_1v", "BSC102", 3, "p1_u3", "Heat Transfer", "PYQ", "2025 Physics Q1(v): Heat transfer in solids without movement of particles occurs by:", "Conduction", "Convection", "Radiation", "Evaporation", "Conduction", "In solids, thermal energy transfers via lattice vibrations/free electrons by conduction.", 2, "2025", false, 31, "25"),
        QuestionEntity("q_bsc102_2025_1vi", "BSC102", 1, "p1_u1", "Gravity Variation", "PYQ", "2025 Physics Q1(vi): Acceleration due to gravity (g) decreases with:", "Altitude only", "Depth only", "Both Altitude & Depth", "Mass increase", "Both Altitude & Depth", "g is maximum at Earth's surface and decreases with both altitude and depth.", 2, "2025", false, 31, "25"),
        QuestionEntity("q_bsc102_2025_1vii", "BSC102", 4, "p1_u4", "Sound Wave Speed", "PYQ", "2025 Physics Q1(vii): Find sound wave velocity if frequency n = 500 Hz and wavelength = 0.68 m.", "340 m/s", "250 m/s", "680 m/s", "170 m/s", "340 m/s", "v = n * lambda = 500 * 0.68 = 340 m/s.", 2, "2025", false, 31, "25"),
        // 2025 Physics Verified Numericals (PDF p. 31 / Book p. 25)
        QuestionEntity("q_bsc102_2025_3b", "BSC102", 1, "p1_u1", "Equations of Motion", "PYQ", "2025 Physics Q3(b): A body starts with u = 10 m/s and accelerates at a = 3 m/s^2 for t = 5 s. Find final velocity v and distance s.", null, null, null, null, "v = 25 m/s, s = 87.5 m", "v = u + at = 10 + 3(5) = 25 m/s; s = ut + 0.5*a*t^2 = 50 + 37.5 = 87.5 m.", 7, "2025", false, 31, "25"),
        QuestionEntity("q_bsc102_2025_5b", "BSC102", 2, "p1_u2", "Young's Modulus Numerical", "PYQ", "2025 Physics Q5(b): A wire of L = 1 m, A = 2e-6 m^2 extends by dL = 1e-3 m under 10 kg load (F = 98 N). Find Young's modulus Y.", null, null, null, null, "4.9 x 10^10 N/m^2", "Y = (F * L)/(A * dL) = (98 * 1)/(2e-6 * 1e-3) = 4.9e10 N/m^2.", 7, "2025", false, 31, "25"),
        QuestionEntity("q_bsc102_2025_6b", "BSC102", 3, "p1_u3", "Thermal Conductivity", "PYQ", "2025 Physics Q6(b): Heat Q = 200 J flows across d = 0.5 m, area A = 10^-4 m^2, temp diff 40 K in 20 s. Find thermal conductivity k.", null, null, null, null, "1250 W/(m*K)", "Verified calculation: k = (Q * d) / (A * dT * t) = (200 * 0.5) / (10^-4 * 40 * 20) = 100 / 0.08 = 1250 W/(m*K).", 7, "2025", false, 31, "25"),
        // 2024 Physics MCQs + Numerical (PDF p. 31 / Book p. 25)
        QuestionEntity("q_bsc102_2024_1i", "BSC102", 1, "p1_u1", "Dimensions of Speed", "PYQ", "2024 Physics Q1(i): Dimensional formula of speed is:", "[MLT^-1]", "[M^0 L^1 T^-1]", "[M^1 L^0 T^-1]", "[M^0 L^1 T^-2]", "[M^0 L^1 T^-1]", "Speed = distance/time => [M^0 L^1 T^-1] (b).", 2, "2024", false, 31, "25"),
        QuestionEntity("q_bsc102_2024_1ii", "BSC102", 2, "p1_u2", "Stokes' Formula", "PYQ", "2024 Physics Q1(ii): Stokes' formula is used to determine:", "Surface tension", "Elastic limit", "Terminal velocity", "Refractive index", "Terminal velocity", "Stokes drag balances weight/buoyancy at terminal velocity v_t = 2r^2(rho-sigma)g/(9*eta) (c).", 2, "2024", false, 31, "25"),
        QuestionEntity("q_bsc102_2024_1iii", "BSC102", 3, "p1_u3", "Thermodynamic Process", "PYQ", "2024 Physics Q1(iii): In an Isobaric process, which quantity remains constant?", "Temperature", "Pressure", "Volume", "Heat", "Pressure", "Isobaric means constant pressure (P = const) (b).", 2, "2024", false, 31, "25"),
        QuestionEntity("q_bsc102_2024_1iv", "BSC102", 4, "p1_u4", "LASER Property", "PYQ", "2024 Physics Q1(iv): LASER light is strictly:", "Polychromatic", "Monochromatic", "Divergent", "Incoherent", "Monochromatic", "LASER emits single-wavelength, coherent, directional light (b).", 2, "2024", false, 31, "25"),
        QuestionEntity("q_bsc102_2024_1v", "BSC102", 2, "p1_u2", "SI Unit of Stress", "PYQ", "2024 Physics Q1(v): What is the SI unit of Stress?", "Newton", "Joule", "N/m^2", "Dimensionless", "N/m^2", "Stress = Force / Area => N/m^2 or Pascal (c).", 2, "2024", false, 31, "25"),
        QuestionEntity("q_bsc102_2024_1vi", "BSC102", 1, "p1_u1", "SI Base Unit", "PYQ", "2024 Physics Q1(vi): What is the SI unit of Temperature?", "Celsius", "Kelvin", "Fahrenheit", "Calorie", "Kelvin", "Kelvin (K) is the fundamental SI unit of thermodynamic temperature (b).", 2, "2024", false, 31, "25"),
        QuestionEntity("q_bsc102_2024_1vii", "BSC102", 2, "p1_u2", "Plasticity", "PYQ", "2024 Physics Q1(vii): Property of a body that cannot return to its original shape after deforming force is removed:", "Plasticity", "Elasticity", "Viscosity", "Rigidity", "Plasticity", "Plasticity is permanent deformation beyond elastic limit (a).", 2, "2024", false, 31, "25"),
        QuestionEntity("q_bsc102_2024_6b", "BSC102", 5, "p1_u5", "Photon Energy", "PYQ", "2024 Physics Q6(b): Find energy of a red photon of wavelength lambda = 695 nm.", null, null, null, null, "2.86 x 10^-19 J (~1.78 eV)", "E = hc/lambda = (6.626e-34 * 3e8) / (695e-9) = 2.86e-19 J (~1.78 eV).", 7, "2024", false, 31, "25"),

        // BSC103 Engineering Chemistry 2025 & 2024 MCQs (PDF p. 35 / Book p. 29)
        QuestionEntity("q_bsc103_2025_1i", "BSC103", 1, "c1_u1", "Fundamental Particles", "PYQ", "2025 Chemistry Q1(i): Which subatomic particle has zero charge?", "Proton", "Electron", "Neutron", "Alpha particle", "Neutron", "Neutron (n^0) carries zero electric charge (c).", 2, "2025", false, 35, "29"),
        QuestionEntity("q_bsc103_2025_1ii", "BSC103", 1, "c1_u1", "Aufbau Principle", "PYQ", "2025 Chemistry Q1(ii): Orbitals are filled in increasing order of energy according to:", "Bohr rule", "Faraday law", "Aufbau Principle", "Arrhenius law", "Aufbau Principle", "Aufbau Principle fills orbitals in increasing (n + l) energy order (c).", 2, "2025", false, 35, "29"),
        QuestionEntity("q_bsc103_2025_1iii", "BSC103", 2, "c1_u2", "Electrochemistry", "PYQ", "2025 Chemistry Q1(iii): Substance showing complete dissociation into ions in water is a:", "Weak electrolyte", "Strong electrolyte", "Non-electrolyte", "Insulator", "Strong electrolyte", "Strong electrolytes undergo nearly 100% ionization in aqueous solution (b).", 2, "2025", false, 35, "29"),
        QuestionEntity("q_bsc103_2025_1iv", "BSC103", 3, "c1_u3", "Metallurgy Reduction", "PYQ", "2025 Chemistry Q1(iv): Reduction extraction of metal from oxide ore in blast furnace is:", "Calcination", "Roasting", "Smelting", "Concentration", "Smelting", "Smelting reduces roasted ore with carbon/flux at high temperature (c).", 2, "2025", false, 35, "29"),
        QuestionEntity("q_bsc103_2025_1v", "BSC103", 4, "c1_u4", "Bakelite Polymer", "PYQ", "2025 Chemistry Q1(v): Bakelite is prepared from phenol and formaldehyde by:", "Addition polymerization", "Condensation polymerization", "Vulcanization", "Electrolysis", "Condensation polymerization", "Bakelite forms cross-linked thermosetting resin via condensation polymerization eliminating H2O (b).", 2, "2025", false, 35, "29"),
        QuestionEntity("q_bsc103_2025_1vi", "BSC103", 4, "c1_u4", "Thermal Insulator", "PYQ", "2025 Chemistry Q1(vi): Which of the following is an engineering thermal insulator?", "Copper", "Glass wool", "Steel", "Aluminium", "Glass wool", "Glass wool traps air pockets, giving very low thermal conductivity (b).", 2, "2025", false, 35, "29"),
        QuestionEntity("q_bsc103_2025_1vii", "BSC103", 5, "c1_u5", "Greenhouse Gas", "PYQ", "2025 Chemistry Q1(vii): Primary greenhouse gas contributing to global warming is:", "Nitrogen", "CO2", "Oxygen", "Argon", "CO2", "Carbon dioxide (CO2) is a primary greenhouse gas alongside CH4 and N2O (b).", 2, "2025", false, 35, "29"),
        // 2024 Chemistry MCQs (PDF p. 35 / Book p. 29)
        QuestionEntity("q_bsc103_2024_1i", "BSC103", 1, "c1_u1", "Copper Ion Config", "PYQ", "2024 Chemistry Q1(i): Electronic configuration of Cu2+ (Z = 29) is:", "[Ar] 3d10 4s1", "[Ar] 3d9", "[Ar] 3d8 4s1", "[Ar] 3d10", "[Ar] 3d9", "Cu is [Ar] 3d10 4s1; removing 2 electrons (4s1 then one 3d) yields [Ar] 3d9.", 2, "2024", false, 35, "29"),
        QuestionEntity("q_bsc103_2024_1ii", "BSC103", 1, "c1_u1", "Bohr Orbits", "PYQ", "2024 Chemistry Q1(ii): Electrons revolving in Bohr discrete orbits:", "Emit X-rays", "Spiral into nucleus", "Do not radiate energy", "Lose mass", "Do not radiate energy", "Bohr stationary orbits have quantized angular momentum and do not radiate energy (c).", 2, "2024", false, 35, "29"),
        QuestionEntity("q_bsc103_2024_1iii", "BSC103", 1, "c1_u1", "Ionization Energy", "PYQ", "2024 Chemistry Q1(iii): Which element is most difficult to ionize (highest IE)?", "Sodium", "Helium", "Lithium", "Potassium", "Helium", "Helium has a completely filled 1s2 duplet close to nucleus, giving highest ionization energy (b).", 2, "2024", false, 35, "29"),
        QuestionEntity("q_bsc103_2024_1iv", "BSC103", 4, "c1_u4", "Synthetic Polymer", "PYQ", "2024 Chemistry Q1(iv): Identify the synthetic addition polymer:", "Starch", "Cellulose", "Natural Rubber", "Polyethylene", "Polyethylene", "Polyethylene is a synthetic addition thermoplastic formed from ethylene monomers (d).", 2, "2024", false, 35, "29"),
        QuestionEntity("q_bsc103_2024_1v", "BSC103", 2, "c1_u2", "Electrochemical Cells", "PYQ", "2024 Chemistry Q1(v): Which of the following is NOT an electrochemical cell?", "Dry cell", "Photovoltaic cell", "Lead-acid cell", "Daniell cell", "Photovoltaic cell", "A photovoltaic cell converts light directly to electricity via semiconductor junction, not redox electrolyte reactions (b).", 2, "2024", false, 35, "29"),
        QuestionEntity("q_bsc103_2024_1", "BSC103", 3, "c1_u3", "Alloys", "PYQ", "Concept MCQ (Book p.28): Which metal is NOT present in German Silver?", "Copper", "Zinc", "Nickel", "Silver", "Silver", "German Silver consists of Cu (50%), Zn (30%), and Ni (20%) — 0% Silver!", 2, "2024", false, 34, "28"),
        QuestionEntity("q_bsc103_model_1", "BSC103", 5, "c1_u5", "BOD vs COD", "MODEL", "AI Model Q(3): Compare BOD and COD for an industrial wastewater sample.", "BOD > COD always", "COD > BOD always", "BOD = 2 * COD", "Both measure inorganic salts only", "COD > BOD always", "COD oxidizes both biodegradable and non-biodegradable organics via K2Cr2O7, so COD > BOD.", 7, "Model 2026", false, 35, "29", ContentLabel.AI_PRACTICE),
        QuestionEntity("q_bsc103_model_2", "BSC103", 4, "c1_u4", "Plastics Comparison", "MODEL", "AI Model Q(1): Distinguish between Thermoplastic and Thermosetting polymers with examples.", null, null, null, null, "Thermoplastic (linear, softens on heat, recyclable: Polyethylene/PVC) vs Thermosetting (cross-linked, infusible: Bakelite).", "Refer to Chapter 6.4 (PDF p.34 / Book p.28) for polymer comparison.", 7, "Model 2026", false, 35, "29", ContentLabel.AI_PRACTICE),
        QuestionEntity("q_bsc103_model_3", "BSC103", 2, "c1_u2", "Faraday Electrolysis Numerical", "MODEL", "AI Model Q(2): State Faraday's 1st & 2nd laws and calculate Cu deposited by 2A for 30 min (E=31.75).", null, null, null, null, "1.184 g", "t = 1800 s => W = (31.75 * 2 * 1800) / 96500 = 1.184 g (Book p.27 Solved Example).", 7, "Model 2026", false, 35, "29", ContentLabel.AI_PRACTICE),

        // BSC102 Engineering Physics Long Written Questions (Master Book + JUT NEP-2024 Syllabus)
        QuestionEntity("q_bsc102_long_1", "BSC102", 2, "p1_u2", "Stress-Strain Curve & Elastic Moduli", "LONG", "Long Written Q(1): Draw and explain the Stress-Strain curve for a ductile metal wire (Fig 5.1), state Hooke's Law, and write the relation between Y, eta, and K.", null, null, null, null, "Proportional Limit -> Elastic Limit -> Yield Point -> UTS -> Fracture; 9/Y = 3/eta + 1/K", "See Chapter 5.2 (PDF p.29 / Book p.23) for Fig 5.1 Stress-Strain regions and elastic moduli.", 7, "Syllabus", false, 29, "23", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_bsc102_long_2", "BSC102", 1, "p1_u1", "Vernier Calipers & Screw Gauge Errors", "LONG", "Long Written Q(2): Define Least Count and Zero Error. Explain Vernier Calipers (LC = 0.01 cm) and Micrometer Screw Gauge (LC = 0.01 mm) with percentage error formula.", null, null, null, null, "LC_V = 1 MSD - 1 VSD = 0.01 cm; LC_S = Pitch / CSD = 0.01 mm; % Error = (dX / X) * 100", "Master Book Unit 1 (PDF p.29 / Book p.23) precision measurement & error analysis.", 7, "Syllabus", false, 29, "23", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_bsc102_long_3", "BSC102", 4, "p1_u4", "He-Ne Gas LASER (632.8 nm)", "LONG", "Long Written Q(3): Define Population Inversion and Stimulated Emission. Explain the construction and working of a He-Ne Gas LASER (632.8 nm) with energy-level diagram (Fig 5.2).", null, null, null, null, "10:1 He:Ne mixture pumps Ne via collisions to metastable states -> 632.8 nm coherent red beam", "Master Book Unit 4 (PDF p.31 / Book p.25) Fig 5.2 He-Ne LASER.", 7, "Syllabus", false, 31, "25", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_bsc102_long_4", "BSC102", 5, "p1_u5", "Coolidge X-Ray Tube & Photoelectric Effect", "LONG", "Long Written Q(4): Explain Coolidge X-Ray tube production (Fig 5.2) and derive Einstein's Photoelectric Equation with minimum X-ray wavelength lambda_min = hc/(eV).", null, null, null, null, "h*f = phi_0 + K_max; lambda_min = h*c / (e*V)", "Master Book Unit 5 (PDF p.31 / Book p.25) Modern Physics & X-rays.", 7, "Syllabus", false, 31, "25", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_bsc102_long_5", "BSC102", 4, "p1_u4", "Optical Fiber, TIR & Numerical Aperture", "LONG", "Long Written Q(5): Explain Total Internal Reflection (TIR) in an Optical Fiber. Define Acceptance Angle and derive Numerical Aperture NA = sqrt(n1^2 - n2^2).", null, null, null, null, "TIR occurs for i > theta_c when n1 > n2; NA = sin(theta_a) = sqrt(n1^2 - n2^2)", "Aligned with JUT BSC102 NEP-2024 Optics syllabus & Snell's Law (PDF p.30).", 7, "Model 2026", false, 30, "24", ContentLabel.AI_PRACTICE),

        // BSC103 Engineering Chemistry Long Written Questions (Master Book + JUT NEP-2024 Syllabus)
        QuestionEntity("q_bsc103_long_1", "BSC103", 1, "c1_u1", "Aufbau Exceptions & Chemical Bonding", "LONG", "Long Written Q(1): State Aufbau Principle and Hund's Rule. Explain Cr(Z=24) and Cu(Z=29) electronic configuration exceptions and compare Ionic vs Covalent bonds.", null, null, null, null, "Cr(24)=[Ar] 3d5 4s1 (half-filled stability); Cu(29)=[Ar] 3d10 4s1 (full-filled stability)", "Master Book Chapter 6.1 (PDF p.33 / Book p.27).", 7, "Syllabus", false, 33, "27", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_bsc103_long_2", "BSC103", 2, "c1_u2", "Lead-Acid Battery & Dry Cell", "LONG", "Long Written Q(2): Explain the construction, electrolyte, and discharging/recharging cell reactions of a Secondary Lead-Acid Storage Battery and contrast with a Primary Dry Cell.", null, null, null, null, "Pb anode + PbO2 cathode + H2SO4 -> discharges to PbSO4 + 2H2O (reversible on charging)", "Master Book Chapter 6.2 (PDF pp.33-34 / Book pp.27-28).", 7, "Syllabus", false, 33, "27", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_bsc103_long_3", "BSC103", 3, "c1_u3", "Metallurgy & Engineering Alloys", "LONG", "Long Written Q(3): Differentiate Calcination, Roasting, and Smelting in metallurgy, and state composition & uses of Duralumin, Gun Metal, German Silver, and Wood's Metal.", null, null, null, null, "Calcination (limited air, carbonates), Roasting (excess O2, sulfides), Smelting (C reduction); German Silver has 0% Ag", "Master Book Chapter 6.3 (PDF p.34 / Book p.28).", 7, "Syllabus", false, 34, "28", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_bsc103_long_4", "BSC103", 4, "c1_u4", "Vulcanization, BOD vs COD & E-Waste", "LONG", "Long Written Q(4): Explain Vulcanization of Natural Rubber (temp & sulfur %), compare BOD vs COD in water analysis, and list E-waste hazards with 3Rs management.", null, null, null, null, "Heating raw rubber at 110-140 C with 3-5% S forms S-S cross-links; COD > BOD; 3Rs: Reduce, Reuse, Recycle", "Master Book Chapters 6.4 & 6.5 (PDF p.34 / Book p.28).", 7, "Syllabus", false, 34, "28", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_bsc103_long_5", "BSC103", 2, "c1_u2", "Electrochemical Corrosion & Zeolite Softening", "LONG", "Long Written Q(5): Explain Electrochemical Corrosion (Hydrogen evolution & Oxygen absorption mechanisms), 3 prevention methods, and Zeolite hard water softening.", null, null, null, null, "Anode oxidizes Fe->Fe2+ + 2e-; Cathode evolves H2 (acidic) or forms OH- (neutral); Zeolite exchanges Na+ for Ca2+/Mg2+", "Aligned with JUT BSC103 NEP-2024 Electrochemistry & Water Chemistry syllabus.", 7, "Model 2026", false, 34, "28", ContentLabel.AI_PRACTICE)
    )

    val answers = listOf(
        AnswerEntity(
            answerId = "ans_bsc102_2025_3b",
            questionId = "q_bsc102_2025_3b",
            subjectCode = "BSC102",
            stepByStepSolution = "Given: Initial velocity u = 10 m/s, acceleration a = 3 m/s^2, time t = 5 s.\nStep 1: Using 1st equation of motion v = u + a*t:\nv = 10 + (3 * 5) = 10 + 15 = 25 m/s.\nStep 2: Using 2nd equation of motion s = u*t + (1/2)*a*t^2:\ns = (10 * 5) + 0.5 * 3 * (5^2) = 50 + 1.5 * 25 = 50 + 37.5 = 87.5 m.",
            finalAnswer = "v = 25 m/s, s = 87.5 m",
            markingSchemeTip = "Write both kinematic equations first and include SI units m/s and m.",
            sourcePdfPage = 31,
            sourceBookPage = "25",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc102_2025_6b",
            questionId = "q_bsc102_2025_6b",
            subjectCode = "BSC102",
            stepByStepSolution = "Given: Q = 200 J, d = 0.5 m, A = 10^-4 m^2, (T1-T2) = 40 K, t = 20 s.\nFormula: Q = k A (T1-T2) t / d\n=> k = (Q * d) / (A * (T1-T2) * t)\n=> k = (200 * 0.5) / (10^-4 * 40 * 20) = 100 / 0.08 = 1250 W/(m*K).",
            finalAnswer = "1250 W/(m*K)",
            markingSchemeTip = "State formula, unit conversion, and final SI unit W/(m*K) clearly.",
            sourcePdfPage = 31,
            sourceBookPage = "25",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc102_2025_5b",
            questionId = "q_bsc102_2025_5b",
            subjectCode = "BSC102",
            stepByStepSolution = "Given: L = 1 m, A = 2e-6 m^2, dL = 1e-3 m, m = 10 kg => F = 10 * 9.8 = 98 N.\nY = (F * L)/(A * dL) = (98 * 1)/(2e-6 * 1e-3) = 4.9 x 10^10 N/m^2.",
            finalAnswer = "4.9 x 10^10 N/m^2",
            markingSchemeTip = "Convert mass (kg) to Force F = mg (98 N) before substituting.",
            sourcePdfPage = 31,
            sourceBookPage = "25",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc102_2024_6b",
            questionId = "q_bsc102_2024_6b",
            subjectCode = "BSC102",
            stepByStepSolution = "Given: lambda = 695 nm = 695e-9 m.\nE = hc/lambda = (6.626e-34 * 3e8) / (695e-9) = 2.86 x 10^-19 J (~1.78 eV).",
            finalAnswer = "2.86 x 10^-19 J (~1.78 eV)",
            markingSchemeTip = "Convert nm to m (10^-9) and show eV conversion (divide by 1.6e-19).",
            sourcePdfPage = 31,
            sourceBookPage = "25",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc102_long_1",
            questionId = "q_bsc102_long_1",
            subjectCode = "BSC102",
            stepByStepSolution = "1. Hooke's Law: Within the proportional limit, Stress is directly proportional to Strain: Stress / Strain = E (Modulus of Elasticity, SI unit N/m^2).\n2. Key Points on Ductile Stress-Strain Curve (Fig 5.1):\n• O to A (Proportional Limit): Straight line obeying Hooke's law.\n• B (Elastic Limit): Maximum stress up to which wire regains original length when unloaded.\n• C (Yield Point): Material begins plastic flow with little increase in load.\n• D (Ultimate Tensile Strength - UTS): Peak stress sustained before necking begins.\n• E (Fracture / Breaking Point): Wire snaps after necking.\n3. Relation Among Moduli (Y = Young's, eta = Rigidity, K = Bulk):\n9/Y = 3/eta + 1/K  (or Y = 9*K*eta / (3K + eta)).",
            finalAnswer = "5 labeled points (A-E) + Hooke's Law + 9/Y = 3/eta + 1/K",
            markingSchemeTip = "Draw Strain on X-axis and Stress on Y-axis and mark Elastic vs Plastic region clearly.",
            sourcePdfPage = 29,
            sourceBookPage = "23",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc102_long_2",
            questionId = "q_bsc102_long_2",
            subjectCode = "BSC102",
            stepByStepSolution = "1. Least Count (LC): The smallest measurement an instrument can resolve accurately.\n2. Vernier Calipers:\n• LC = 1 MSD - 1 VSD (Typically 1 mm - 0.9 mm = 0.1 mm = 0.01 cm).\n• Total Reading = MSR + (VSR * LC) +/- Zero Error correction.\n• Uses: External diameter (lower jaws), internal diameter (upper jaws), depth (tail).\n3. Micrometer Screw Gauge:\n• Pitch = distance moved in 1 full rotation (1 mm). Circular Scale Divisions (CSD) = 100.\n• LC = Pitch / CSD = 1 mm / 100 = 0.01 mm.\n• Ratchet ensures uniform gentle contact without backlash error.\n4. Percentage Error: If X = X_0 +/- dX, % Error = (dX / X_0) * 100.\nExample (Book p.23): 1.00 +/- 0.02 mm => (0.02/1.00)*100 = 2%.",
            finalAnswer = "Vernier LC = 0.01 cm; Screw Gauge LC = 0.01 mm; % Error = (dX/X)*100",
            markingSchemeTip = "Mention how positive zero error is subtracted and negative zero error is added.",
            sourcePdfPage = 29,
            sourceBookPage = "23",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc102_long_3",
            questionId = "q_bsc102_long_3",
            subjectCode = "BSC102",
            stepByStepSolution = "1. Key Terms:\n• Population Inversion: Maintaining more atoms in excited metastable state than ground state (N2 > N1).\n• Stimulated Emission: An incident photon triggers an excited atom to emit an identical coherent, in-phase photon.\n2. Construction of He-Ne LASER (Fig 5.2):\n• Quartz discharge tube filled with Helium & Neon in 10:1 ratio at ~1 mm Hg pressure.\n• Optical resonator cavity: One 100% reflecting mirror and one partially reflecting output mirror.\n3. Working:\n• RF/DC electrical discharge excites He atoms to F2 (20.61 eV) and F3 metastable levels.\n• He atoms transfer energy via resonant collision to Ne atoms (E4=18.70 eV, E6=20.66 eV).\n• Population inversion forms between E6 and E3 -> Stimulated transition emits 632.8 nm red LASER beam.\n4. Applications: Fiber-optic communications, barcode scanners, holography, precision alignment.",
            finalAnswer = "Continuous 632.8 nm red LASER via 10:1 He:Ne resonant energy transfer",
            markingSchemeTip = "Draw the 4-level He-Ne energy transition diagram and label 632.8 nm wavelength.",
            sourcePdfPage = 31,
            sourceBookPage = "25",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc102_long_4",
            questionId = "q_bsc102_long_4",
            subjectCode = "BSC102",
            stepByStepSolution = "Part A — Coolidge X-Ray Tube (Fig 5.2):\n• Evacuated glass bulb containing a heated Tungsten filament cathode (thermionic electron source) and a heavy water/copper-cooled Tungsten anode target angled at 45 deg.\n• High DC accelerating voltage V (20-100 kV) speeds electrons into target, converting ~1% energy into X-rays (99% heat).\n• Minimum X-ray wavelength occurs when full electron KE converts to 1 photon: eV = hc / lambda_min => lambda_min = hc / (eV).\n\nPart B — Einstein's Photoelectric Equation:\n• Photon energy E = h*f is shared between work function phi_0 (threshold energy h*f_0) and maximum kinetic energy K_max of emitted photoelectron:\n  h*f = phi_0 + (1/2) m v_max^2.\n• Threshold condition: Photoemission occurs only if f >= f_0 (intensity controls current, frequency controls K_max).",
            finalAnswer = "lambda_min = hc/(eV);  h*f = phi_0 + (1/2) m v_max^2",
            markingSchemeTip = "Include Coolidge tube labels (Tungsten filament, cooling fins, 45 deg target, HV supply).",
            sourcePdfPage = 31,
            sourceBookPage = "25",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc102_long_5",
            questionId = "q_bsc102_long_5",
            subjectCode = "BSC102",
            stepByStepSolution = "1. Total Internal Reflection (TIR) Principle:\n• Optical fiber has an inner glass/plastic Core (refractive index n1) surrounded by Cladding (n2, where n1 > n2).\n• Light entering core strikes core-cladding boundary at angle i > critical angle theta_c = sin^-1(n2/n1) and reflects repeatedly with minimal attenuation.\n2. Acceptance Angle (theta_a):\n• Maximum launch angle at fiber air interface (n0 = 1) for which ray undergoes TIR inside the core.\n3. Derivation of Numerical Aperture (NA):\n• By Snell's Law at air-core entry: n0 * sin(theta_a) = n1 * sin(theta_r).\n• At core-cladding critical bounce: theta_r = 90 - theta_c => sin(theta_r) = cos(theta_c) = sqrt(1 - (n2/n1)^2).\n• For n0 = 1: NA = sin(theta_a) = sqrt(n1^2 - n2^2).\n4. Advantages in ECE: High bandwidth, low loss, immune to EMI, lightweight.",
            finalAnswer = "NA = sin(theta_a) = sqrt(n1^2 - n2^2), requiring n1 > n2",
            markingSchemeTip = "Draw core, cladding, launch cone (theta_a), and zigzag TIR path clearly.",
            sourcePdfPage = 30,
            sourceBookPage = "24",
            contentLabel = ContentLabel.AI_PRACTICE
        ),
        AnswerEntity(
            answerId = "ans_bsc103_model_2",
            questionId = "q_bsc103_model_2",
            subjectCode = "BSC103",
            stepByStepSolution = "1. Thermoplastic Polymers:\n• Structure: Linear or slightly branched long polymer chains held by weak van der Waals forces.\n• Heat Behavior: Soften on heating and harden on cooling reversibly (can be remolded & recycled).\n• Polymerization: Mostly addition polymerization.\n• Examples: Polyethylene (PE), PVC, Polystyrene, Nylon.\n\n2. Thermosetting Polymers:\n• Structure: Heavily cross-linked 3D covalent network.\n• Heat Behavior: Set permanently when molded; do NOT soften on reheating and char at very high temp (cannot be recycled).\n• Polymerization: Condensation polymerization (eliminating H2O/NH3).\n• Examples: Bakelite (Phenol-Formaldehyde, used in PCB & switches), Melamine, Epoxy resin.",
            finalAnswer = "Thermoplastic = linear & remoldable (PVC/PE); Thermosetting = 3D cross-linked & permanent (Bakelite)",
            markingSchemeTip = "Present a crisp 4-row comparison table (Structure, Heating, Recycling, Examples) for full 7 marks.",
            sourcePdfPage = 34,
            sourceBookPage = "28",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc103_model_3",
            questionId = "q_bsc103_model_3",
            subjectCode = "BSC103",
            stepByStepSolution = "1st Law: W = ZIt = EIt/96500.\n2nd Law: W1/W2 = E1/E2.\nNumerical: t = 30*60 = 1800 s => W = (31.75 * 2 * 1800)/96500 = 1.184 g.",
            finalAnswer = "1.184 g of Cu deposited",
            markingSchemeTip = "Always convert time from minutes to seconds.",
            sourcePdfPage = 33,
            sourceBookPage = "27",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc103_long_1",
            questionId = "q_bsc103_long_1",
            subjectCode = "BSC103",
            stepByStepSolution = "1. Aufbau Principle: Orbitals fill in increasing order of energy (n + l rule: 1s < 2s < 2p < 3s < 3p < 4s < 3d...).\n2. Hund's Rule of Maximum Multiplicity: Electrons occupy degenerate orbitals (p, d, f) singly with parallel spins before pairing.\n3. Exceptions due to Extra Stability of Half-Filled (d5) & Fully-Filled (d10) Subshells:\n• Cr (Z=24): Expected [Ar] 3d4 4s2 -> Actual [Ar] 3d5 4s1.\n• Cu (Z=29): Expected [Ar] 3d9 4s2 -> Actual [Ar] 3d10 4s1 (Cu2+ = [Ar] 3d9).\n4. Ionic vs Covalent Bonding:\n• Ionic: Complete electron transfer (metal -> non-metal, e.g., NaCl); crystalline, high MP, conducts when molten/aqueous.\n• Covalent: Mutual electron sharing (e.g., CH4, Cl2, Si crystal); directional, lower MP, poor conductors.",
            finalAnswer = "Cr(24)=[Ar] 3d5 4s1; Cu(29)=[Ar] 3d10 4s1; Ionic (transfer) vs Covalent (sharing)",
            markingSchemeTip = "Explicitly state symmetry & exchange energy as reason for Cr/Cu 3d stability.",
            sourcePdfPage = 33,
            sourceBookPage = "27",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc103_long_2",
            questionId = "q_bsc103_long_2",
            subjectCode = "BSC103",
            stepByStepSolution = "1. Primary Dry Cell (Leclanche) vs Secondary Lead-Acid Battery:\n• Dry Cell is non-reversible (~1.5 V, Zn anode, carbon cathode + MnO2/NH4Cl paste).\n• Lead-Acid is rechargeable (~2 V per cell, 6 cells = 12 V automotive/inverter battery).\n2. Lead-Acid Construction:\n• Anode (-): Spongy Lead (Pb) grid; Cathode (+): Lead Dioxide (PbO2) paste grid.\n• Electrolyte: ~38% dilute H2SO4 (sp. gravity ~1.28).\n3. Discharging Reactions (Supplying Power):\n• Anode: Pb + SO4^2- -> PbSO4 + 2e-\n• Cathode: PbO2 + SO4^2- + 4H+ + 2e- -> PbSO4 + 2H2O\n• Net Discharge: Pb + PbO2 + 2H2SO4 -> 2PbSO4 + 2H2O (H2SO4 density drops).\n4. Charging Reaction (External DC Reverses Cell):\n2PbSO4 + 2H2O -> Pb + PbO2 + 2H2SO4.",
            finalAnswer = "Discharge: Pb + PbO2 + 2H2SO4 -> 2PbSO4 + 2H2O (reversible via external DC)",
            markingSchemeTip = "Write anode, cathode, and overall reversible arrow equation cleanly.",
            sourcePdfPage = 33,
            sourceBookPage = "27",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc103_long_3",
            questionId = "q_bsc103_long_3",
            subjectCode = "BSC103",
            stepByStepSolution = "1. Core Metallurgy Processes:\n• Calcination: Heating carbonate/hydrated ore strongly in ABSENCE or limited air below MP (ZnCO3 -> ZnO + CO2).\n• Roasting: Heating sulfide ore in EXCESS air/O2 below MP (2ZnS + 3O2 -> 2ZnO + 2SO2).\n• Smelting: Reducing roasted oxide ore to molten metal using Coke (C/CO) + Flux (removes gangue as Slag) in blast furnace.\n2. Four Key Engineering Alloys (Book p.28 Table):\n• Duralumin (Al 95%, Cu 4%, Mg 0.5%, Mn 0.5%): Aircraft & light frames.\n• Gun Metal (Cu 88%, Sn 10%, Zn 2%): Gears, bearings, steam valves.\n• German Silver (Cu 50%, Zn 30%, Ni 20% — 0% Silver!): Resistors, utensils, decorative hardware.\n• Wood's Metal (Bi 50%, Pb 25%, Sn 12.5%, Cd 12.5%, MP ~70 C): Fire sprinklers & thermal fuses.",
            finalAnswer = "Calcination (no air) vs Roasting (excess O2) vs Smelting (C reduction) + 4 Alloys table",
            markingSchemeTip = "Highlight that German Silver contains 0% Silver and Wood's Metal melts at ~70 C.",
            sourcePdfPage = 34,
            sourceBookPage = "28",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc103_long_4",
            questionId = "q_bsc103_long_4",
            subjectCode = "BSC103",
            stepByStepSolution = "1. Vulcanization of Rubber:\n• Natural rubber (polyisoprene) is sticky when warm and brittle when cold.\n• Process: Heating raw rubber at 110-140 C with 3-5% Sulfur (S) creates disulfide (-S-S-) cross-links between polymer chains, dramatically improving elasticity, tensile strength, and wear resistance.\n2. BOD vs COD in Water Quality:\n• BOD (Biochemical Oxygen Demand): O2 consumed by aerobic microbes in 5 days at 20 C to oxidize biodegradable organics.\n• COD (Chemical Oxygen Demand): O2 equivalent required by strong chemical oxidant (K2Cr2O7) to oxidize BOTH biodegradable & non-biodegradable organics.\n• Always COD > BOD.\n3. E-Waste & 3Rs:\n• Discarded PCBs, CRTs, and batteries leach toxic Lead (Pb), Mercury (Hg), Cadmium (Cd).\n• Sustainable strategy: Reduce consumption, Reuse functional components, Recycle precious metals safely.",
            finalAnswer = "Vulcanization (110-140 C, 3-5% S); COD > BOD; E-waste 3Rs (Pb/Hg/Cd)",
            markingSchemeTip = "Quote exact vulcanization temperature (110-140 C) and sulfur percentage (3-5%).",
            sourcePdfPage = 34,
            sourceBookPage = "28",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_bsc103_long_5",
            questionId = "q_bsc103_long_5",
            subjectCode = "BSC103",
            stepByStepSolution = "1. Electrochemical (Wet) Corrosion Mechanism:\n• Anodic Oxidation: Metal dissolves as ions: Fe -> Fe2+ + 2e-.\n• Cathodic Reduction depends on medium:\n  (a) Hydrogen Evolution (acidic, O2 absent): 2H+ + 2e- -> H2(g).\n  (b) Oxygen Absorption (neutral/alkaline, O2 present): O2 + 2H2O + 4e- -> 4OH- (forms rust Fe2O3·xH2O).\n2. Three Prevention Methods:\n• Galvanization (Zn sacrificial coating on steel) & Tinning.\n• Sacrificial Anode Cathodic Protection (connect Mg/Zn block to pipelines).\n• Barrier coatings (paints, electroplating, corrosion inhibitors).\n3. Zeolite (Permutit) Water Softening:\n• Hydrated sodium aluminosilicate (Na2Z) exchanges Na+ ions for hardness-causing Ca2+ and Mg2+:\n  Na2Z + CaCl2 -> CaZ + 2NaCl.\n• Exhausted CaZ/MgZ bed is regenerated with 10% brine (NaCl) solution.",
            finalAnswer = "Anode Fe->Fe2++2e-; Cathode H2 evolution/O2 absorption; Prevention + Zeolite Na2Z",
            markingSchemeTip = "Write separate anode and cathode half-cell reactions for both H2 evolution and O2 absorption.",
            sourcePdfPage = 34,
            sourceBookPage = "28",
            contentLabel = ContentLabel.AI_PRACTICE
        )
    )
}
