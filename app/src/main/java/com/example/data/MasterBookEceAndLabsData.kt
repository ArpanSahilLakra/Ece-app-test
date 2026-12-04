package com.example.data

object MasterBookEceAndLabsData {

    val chapters = listOf(
        ChapterEntity("ece_u1", "ECE101", 1, "Basics of Electronic Components", "Resistors, 4-band color codes, inductors, capacitors, Multimeter, LCR, CRO, RPS, Soldering (300-350 C) & ESD.", false, 37, "31"),
        ChapterEntity("ece_u2", "ECE101", 2, "Semiconductor Devices", "PN & Zener diodes, HWR/Center-Tap/Bridge Rectifiers + C-Filter, BJT CE characteristics, MOSFET & SCR.", false, 38, "32"),
        ChapterEntity("ece_u3", "ECE101", 3, "Opto-Electronic Devices", "LED current limiting resistor, LDR (CdS), Photodiode vs Phototransistor.", false, 39, "33"),
        ChapterEntity("ece_u4", "ECE101", 4, "Sensors & Actuators", "Passive vs Active sensors (RTD, Thermocouple, Strain Gauge, Piezo) & DC/Stepper/Servo actuators.", false, 39, "33")
    )

    val topics = listOf(
        TopicEntity("t_ece_1", "ece_u1", "ECE101", 1, "Passive Components, Tools & ESD", "R=rho*L/A, 4-band color code, C=eps*A/d, CRO Lissajous, Soldering 300-350 C, ESD strap.", 37, "31"),
        TopicEntity("t_ece_2", "ece_u2", "ECE101", 2, "Diodes, Rectifiers, BJT, MOSFET & SCR", "0.7V Si / 0.3V Ge, Zener <6V vs Avalanche >6V, Table 7.1 Rectifiers, BJT CE curves, MOSFET, SCR.", 38, "32"),
        TopicEntity("t_ece_3", "ece_u3", "ECE101", 3, "Opto-Electronic Components", "LED R=(Vcc-Vf)/If, LDR photoresistor, Photodiode vs Phototransistor.", 39, "33"),
        TopicEntity("t_ece_4", "ece_u4", "ECE101", 4, "Sensors & Actuators", "Active vs Passive transducers, Relay, DC Motor, Stepper & Servo motors.", 39, "33")
    )

    val lessons = listOf(
        LessonEntity(
            lessonId = "l_ece_u1_1",
            chapterId = "ece_u1",
            subjectCode = "ECE101",
            unitNumber = 1,
            topicId = "t_ece_1",
            title = "Passive Components, 4-Band Color Code, CRO & Soldering",
            hinglishExplanation = "Electronics ke 3 pillars hain R, L, C! Resistor current ko rokta hai (4-band color code: BB ROY of Great Britain had a Very Good Wife). CRO se hum AC waveform ka amplitude aur frequency live dekhte hain, aur PCB soldering 300-350 C par 60/40 Tin-Lead solder se hoti hai!",
            dailyLifeExample = "Mobile charger ke andar resistors, inductor coils, capacitors aur soldered green PCB board sab ek saath kaam karte hain.",
            formalDefinition = "R = rho*L/A, C = epsilon*A/d, L = (mu*N^2*A)/l. Series resistors add (R1+R2); Series capacitors add inversely (1/C = 1/C1 + 1/C2). ESD wrist strap (1 MOhm safety resistor) prevents MOSFET gate breakdown.",
            formula = "R = (d1*10 + d2) * 10^d3 +/- tol   |   C_series^-1 = C1^-1 + C2^-1",
            workedExample = "Solved Ex (Book p.31): Red-Violet-Orange-Gold => Red(2), Violet(7), Orange(x10^3), Gold(+/-5%) = 27 kOhm +/- 5%.",
            examTip = "Capacitors in series combine like resistors in parallel! Don't confuse them in MCQs.",
            diagramKey = "RESISTOR_CALC",
            sourcePdfPage = 37,
            sourceBookPage = "31"
        ),
        LessonEntity(
            lessonId = "l_ece_u2_1",
            chapterId = "ece_u2",
            subjectCode = "ECE101",
            unitNumber = 2,
            topicId = "t_ece_2",
            title = "PN & Zener Diodes + Rectifiers Comparison (Table 7.1)",
            hinglishExplanation = "PN junction current ke liye one-way gate hai: Silicon ke liye 0.7 V aur Germanium ke liye 0.3 V par chalu hota hai. Zener diode reverse bias mein Voltage Regulator ki tarah kaam karta hai (<6V Zener effect, >6V Avalanche). Bridge Rectifier bina center-tap ke 81.2% efficiency deta hai!",
            dailyLifeExample = "AC wall socket ko mobile ke 5V DC mein badalne ke liye 4-diode Bridge Rectifier + Capacitor filter use hota hai.",
            formalDefinition = "Table 7.1 (Book p.32): Half-Wave (1 diode, eta=40.6%, gamma=1.21, PIV=Vm, f_out=f_in); Center-Tap Full-Wave (2 diodes, eta=81.2%, gamma=0.48, PIV=2Vm, f_out=2*f_in); Bridge (4 diodes, eta=81.2%, gamma=0.48, PIV=Vm, f_out=2*f_in).",
            formula = "V_dc (FWR) = 2 V_m / pi   |   gamma_HWR = 1.21   |   gamma_FWR = 0.48",
            workedExample = "If transformer secondary Vrms = 12 V, Vm = 12*sqrt(2) = 16.97 V, Bridge PIV rating >= 17 V (whereas Center-tap needs PIV >= 34 V!).",
            examTip = "Memorize Table 7.1 completely! JUT 2025 & Model papers ask Bridge vs Center-Tap PIV and Ripple Factor.",
            diagramKey = "DIODE_RECTIFIER",
            sourcePdfPage = 38,
            sourceBookPage = "32"
        ),
        LessonEntity(
            lessonId = "l_ece_u2_2",
            chapterId = "ece_u2",
            subjectCode = "ECE101",
            unitNumber = 2,
            topicId = "t_ece_2",
            title = "BJT CE Characteristics, MOSFET & SCR",
            hinglishExplanation = "BJT ek current-controlled device hai (I_E = I_B + I_C, beta = I_C/I_B). Switch ke liye Cutoff aur Saturation use karo, Amplifier ke liye Active Region! MOSFET voltage-controlled hai (high input impedance) aur SCR ek 4-layer PNPN thyristor switch hai.",
            dailyLifeExample = "Audio speaker amplifier BJT ke Active Region mein kaam karta hai; fan speed regulator mein SCR/TRIAC lagta hai.",
            formalDefinition = "BJT Common-Emitter (Fig 7.2): Cutoff (both junctions reverse, OFF switch), Saturation (both forward, ON switch), Active (EB forward, CB reverse, linear amplification). Thermal Runaway: self-heating raises I_C => more heat => destruction unless stabilized.",
            formula = "I_E = I_B + I_C   |   beta = I_C / I_B   |   alpha = beta / (1 + beta)",
            workedExample = "2025 PYQ Concept: If I_B = 50 uA and beta = 100, then I_C = 100 * 50 uA = 5 mA and I_E = 5.05 mA.",
            examTip = "Draw CE Output Curves (Ic vs Vce for steps of Ib) clearly marking Cutoff, Saturation & Active regions (Fig 7.2).",
            diagramKey = "BJT_CE_CURVE",
            sourcePdfPage = 38,
            sourceBookPage = "32"
        ),
        LessonEntity(
            lessonId = "l_ece_u3_1",
            chapterId = "ece_u3",
            subjectCode = "ECE101",
            unitNumber = 3,
            topicId = "t_ece_3",
            title = "Opto-Electronics, Sensors & Actuators (Units 3 & 4)",
            hinglishExplanation = "LED ko hamesha series resistor ke saath lagao warna burn ho jayegi: R = (Vcc - Vf)/If. LDR ka resistance roshni badhne par kam hota hai (Automatic street light!). Passive sensors ko external power chahiye (RTD, Strain gauge), Active sensors khud voltage banate hain (Thermocouple, Piezo).",
            dailyLifeExample = "Automatic street light raat ko LDR se on hoti hai; gas stove lighter mein Piezoelectric crystal spark banata hai.",
            formalDefinition = "LED: Forward-biased electroluminescent junction. Photodiode: reverse-biased fast detector vs Phototransistor: high beta gain. Actuators convert electrical signals into mechanical motion (Relay, DC, Stepper, Servo).",
            formula = "R_LED = (V_CC - V_F) / I_F",
            workedExample = "For V_CC = 5V, red LED V_F = 2V, desired I_F = 15 mA => R = (5 - 2)/0.015 = 200 Ohm (use standard 220 Ohm).",
            examTip = "Differentiate Active vs Passive sensors with 2 examples each for crisp 7-mark JUT answers.",
            sourcePdfPage = 39,
            sourceBookPage = "33"
        )
    )

    val formulas = listOf(
        FormulaEntity("f_ece_1", "ECE101", 1, "Resistance, Capacitance & Inductance", "R = rho*L/A  |  C = epsilon*A/d  |  L = mu*N^2*A/l", "rho=resistivity, eps=permittivity, mu=permeability, N=turns", "Ohm / Farad / Henry", "Longer wire increases R; closer plates increase C.", false, 37, "31"),
        FormulaEntity("f_ece_2", "ECE101", 2, "Diode Shockley Equation & Cut-In", "I = I_s (e^(V / (n*V_T)) - 1)  |  Si=0.7V, Ge=0.3V", "V_T ~ 26mV at 300K, n=1..2 ideality factor", "Ampere (A)", "Si needs 0.7V to wake up, Ge needs only 0.3V.", false, 38, "32"),
        FormulaEntity("f_ece_3", "ECE101", 2, "Rectifier Metrics (HWR vs Bridge)", "HWR: eta=40.6%, r=1.21, PIV=Vm  |  Bridge: eta=81.2%, r=0.48, PIV=Vm", "eta=efficiency, r=ripple factor, PIV=Peak Inverse Voltage", "Dimensionless", "Bridge doubles efficiency to 81.2% with HALF the PIV of Center-Tap!", false, 38, "32"),
        FormulaEntity("f_ece_4", "ECE101", 2, "BJT Current Relations", "I_E = I_B + I_C  |  beta = I_C/I_B  |  alpha = I_C/I_E", "I_E=Emitter, I_B=Base, I_C=Collector current", "Ampere (A)", "Emitter is total sum; Collector is almost equal to Emitter.", false, 38, "32"),
        FormulaEntity("f_ece_5", "ECE101", 3, "LED Current Limiting Resistor", "R = (V_CC - V_F) / I_F", "V_CC=supply, V_F=LED forward drop (~2V), I_F=forward current", "Ohm", "Subtract LED voltage from supply, divide by LED current.", false, 39, "33")
    )

    val questions = listOf(
        // Official 2025 NEP ECE101 Q1 MCQs (7 x 2M = 14M, PDF p. 40 / Book p. 34)
        QuestionEntity("q_ece_2025_1i", "ECE101", 1, "ece_u1", "LCR Meter", "PYQ", "2025 ECE101 Q1(i): Which instrument is used to measure Inductance accurately?", "CRO", "Voltmeter", "LCR meter", "Ammeter", "LCR meter", "LCR meter measures Inductance (L), Capacitance (C), and Resistance (R) accurately (c).", 2, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_1ii", "ECE101", 2, "ece_u2", "Ideal Diode", "PYQ", "2025 ECE101 Q1(ii): In forward bias, an ideal PN junction diode acts as a:", "Open circuit", "Short circuit", "High resistance", "Capacitor", "Short circuit", "An ideal forward-biased diode offers zero resistance and acts as a closed switch / short circuit (b).", 2, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_1iii", "ECE101", 2, "ece_u2", "Ripple Factor", "PYQ", "2025 ECE101 Q1(iii): Which rectifier configuration gives the minimum ripple factor?", "Half-wave rectifier", "Center-tap without filter", "Bridge rectifier with filter", "Half-wave with resistor", "Bridge rectifier with filter", "Bridge rectifier with capacitor filter lowers ripple drastically below gamma = 0.482 (c).", 2, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_1iv", "ECE101", 3, "ece_u3", "LED Principle", "PYQ", "2025 ECE101 Q1(iv): An LED emits light based on the principle of:", "Thermionic emission", "Photoelectric effect", "Electroluminescence", "Seebeck effect", "Electroluminescence", "Forward-biased GaAs/GaP LED radiates photons via electroluminescence on electron-hole recombination (c).", 2, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_1v", "ECE101", 3, "ece_u3", "Light Detection", "PYQ", "2025 ECE101 Q1(v): Which device is used for light detection?", "LDR", "Photodiode", "Phototransistor", "All of the above (LDR, Photodiode)", "All of the above (LDR, Photodiode)", "LDR, Photodiode, and Phototransistor all detect incident optical light (d).", 2, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_1vi", "ECE101", 4, "ece_u4", "Passive Sensors", "PYQ", "2025 ECE101 Q1(vi): Which of the following is a passive sensor (needs external excitation)?", "Thermistor", "LDR", "Strain gauge", "All of the above (Thermistor, LDR, Strain gauge)", "All of the above (Thermistor, LDR, Strain gauge)", "Thermistor, LDR, and Strain gauge vary R passively and require external excitation (d).", 2, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_1vii", "ECE101", 4, "ece_u4", "Common Actuator", "PYQ", "2025 ECE101 Q1(vii): Which of the following is a commonly used actuator?", "Thermocouple", "LDR", "Relay", "Strain gauge", "Relay", "A Relay converts electrical control current into mechanical switch actuation (c).", 2, "2025", false, 40, "34"),
        // 2025 ECE101 Q2-Q6 Descriptive Solution Guide (PDF p. 40 / Book p. 34)
        QuestionEntity("q_ece_2025_2a", "ECE101", 1, "ece_u1", "Passive Components R, L, C", "PYQ", "2025 ECE101 Q2(a): Define Passive Components (R, L, C), draw symbols, list types & ECE applications.", null, null, null, null, "R opposes current (V=IR), C stores E-field energy (Q=CV), L stores B-field energy (v=L di/dt).", "See PDF p.37 & p.40 Solution Guide for symbols, types, and ECE circuit applications.", 7, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_2b", "ECE101", 2, "ece_u2", "MOSFET & SCR", "PYQ", "2025 ECE101 Q2(b): Explain MOSFET (voltage-controlled switch/amplifier) & SCR (4-layer PNPN power switch).", null, null, null, null, "MOSFET: V_GS controlled (~10^12 Ohm input Z); SCR: 4-layer PNPN, gate-triggered, commutation turn-off.", "Contrast voltage-controlled MOSFET with latched PNPN SCR on PDF p.38-40.", 7, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_3a", "ECE101", 2, "ece_u2", "Zener Diode Regulator", "PYQ", "2025 ECE101 Q3(a): Explain Zener diode reverse breakdown (V_Z) and its use as a voltage regulator.", null, null, null, null, "Heavily doped PN diode operated in reverse breakdown V_Z maintains constant load voltage.", "Zener (<6V tunneling, neg TC) vs Avalanche (>6V impact ionization).", 7, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_3b", "ECE101", 2, "ece_u2", "Diode V-I Curve", "PYQ", "2025 ECE101 Q3(b): Sketch PN Diode V-I characteristics showing Forward (V_gamma = 0.7V Si) and Reverse regions.", null, null, null, null, "Forward cut-in 0.7V Si (0.3V Ge); Reverse tiny leakage I_s until breakdown.", "Include Fig 7.1 axes and cut-in/breakdown knees.", 7, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_4ab", "ECE101", 3, "ece_u3", "LED, Photodiode & LDR", "PYQ", "2025 ECE101 Q4(a)-(b): Explain LED working and compare Photodiode (fast, reverse bias) vs LDR (slow, passive).", null, null, null, null, "LED uses forward electroluminescence; Photodiode gives ns reverse response vs slow resistive CdS LDR.", "See Chapter 7.3 & p.40 Solution Guide.", 14, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_5ab", "ECE101", 4, "ece_u4", "Sensors & Actuators", "PYQ", "2025 ECE101 Q5(a)-(b): Differentiate Active vs Passive sensors and explain common Actuators.", null, null, null, null, "Active (Thermocouple, Piezo) self-generate; Passive (RTD, LDR, Strain Gauge) need supply; Actuators: Relay, Solenoid, Motors.", "Include 2+ examples per category.", 14, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_6a", "ECE101", 2, "ece_u2", "Half-Wave Rectifier", "PYQ", "2025 ECE101 Q6(a): Explain Half-Wave Rectifier with metrics (eta = 40.6%, gamma = 1.21, PIV = Vm).", null, null, null, null, "1 diode + transformer + load; eta_max = 40.6%, ripple factor = 1.21, PIV = Vm.", "Quote exact Table 7.1 values (PDF p.38).", 7, "2025", false, 40, "34"),
        QuestionEntity("q_ece_2025_6b", "ECE101", 4, "ece_u4", "Temp-Controlled Fan", "PYQ", "2025 ECE101 Q6(b): Block diagram & working of temperature-controlled fan.", null, null, null, null, "LM35/Thermistor senses heat -> Comparator/BJT driver -> Relay triggers DC/AC Fan.", "Show sensor -> driver -> actuator signal chain.", 7, "2025", false, 40, "34"),
        // Chapter 7 Concept Practice MCQs & AI Model Questions (PDF pp. 37-40)
        QuestionEntity("q_ece_prac_1", "ECE101", 1, "ece_u1", "Resistor Color Code", "PRACTICE", "Book Practice (p.31): What is the resistance for Red-Violet-Orange-Gold bands?", "2.7 kOhm +/- 5%", "27 kOhm +/- 5%", "270 kOhm +/- 10%", "27 Ohm +/- 5%", "27 kOhm +/- 5%", "Red=2, Violet=7, Orange=10^3, Gold=+/-5% => 27 * 1000 = 27 kOhm +/- 5%.", 2, "Practice", false, 37, "31", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_ece_prac_2", "ECE101", 2, "ece_u2", "PN Junction Barrier", "PRACTICE", "Concept Check (p.32): At room temperature, the barrier potential of a Silicon PN diode is:", "0.2 V", "0.3 V", "0.7 V", "1.1 V", "0.7 V", "Silicon diode cut-in / barrier potential is 0.7 V (Germanium is 0.3 V).", 2, "Practice", false, 38, "32", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_ece_prac_3", "ECE101", 2, "ece_u2", "Bridge Rectifier", "PRACTICE", "Concept Check (p.32): How many diodes are used in a standard Bridge Rectifier?", "1", "2", "3", "4", "4", "A bridge rectifier arranges 4 diodes in a bridge network to rectify both AC half-cycles.", 2, "Practice", false, 38, "32", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_ece_prac_4", "ECE101", 2, "ece_u2", "BJT Active Region", "PRACTICE", "Concept Check (p.32): To operate a BJT as a linear amplifier, it must be biased in which region?", "Cutoff", "Saturation", "Active Region", "Breakdown", "Active Region", "Active region has Emitter-Base forward biased and Collector-Base reverse biased.", 2, "Practice", false, 38, "32", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_ece_prac_5", "ECE101", 2, "ece_u2", "MOSFET Control", "PRACTICE", "Concept Check (p.32): A MOSFET is primarily a:", "Current-controlled device", "Voltage-controlled device", "Magnetic-controlled device", "Light-controlled device", "Voltage-controlled device", "Gate-source voltage V_GS controls drain current with ~10^12 Ohm input impedance.", 2, "Practice", false, 38, "32", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_ece_prac_6", "ECE101", 3, "ece_u3", "LDR", "PRACTICE", "Concept Check (p.33): As light intensity falling on an LDR increases, its resistance:", "Increases", "Decreases", "Remains constant", "Becomes negative", "Decreases", "CdS LDR resistance drops from MOhm in dark to a few Ohm in bright light.", 2, "Practice", false, 39, "33", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_ece_prac_7", "ECE101", 4, "ece_u4", "Active Sensor", "PRACTICE", "Concept Check (p.33): Which of the following is an active (self-generating) sensor?", "LDR", "Thermistor", "Thermocouple", "Strain Gauge", "Thermocouple", "Thermocouple generates a Seebeck voltage proportional to temperature difference without external supply.", 2, "Practice", false, 39, "33", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_ece_model_1", "ECE101", 2, "ece_u2", "Bridge Rectifier Derivation", "MODEL", "AI Model Q(1): Derive ripple factor and efficiency of a Bridge Rectifier.", null, null, null, null, "eta_max = 81.2%, gamma = 0.482, PIV = Vm", "See Table 7.1 (PDF p.38) & full Bridge derivation.", 7, "Model 2026", false, 40, "34", ContentLabel.AI_PRACTICE),
        QuestionEntity("q_ece_model_2", "ECE101", 2, "ece_u2", "Zener Shunt Regulator", "MODEL", "AI Model Q(2): Explain Zener diode as a shunt voltage regulator with circuit diagram.", null, null, null, null, "Series resistor R_s drops excess voltage while reverse Zener clamps V_out = V_Z.", "Maintains constant load voltage across supply and load variations.", 7, "Model 2026", false, 40, "34", ContentLabel.AI_PRACTICE),
        QuestionEntity("q_ece_model_3", "ECE101", 3, "ece_u3", "LED Resistor Design", "MODEL", "AI Model Practice: Calculate the series resistor needed for a 2V, 20mA LED powered from a 9V battery.", "220 Ohm", "350 Ohm", "470 Ohm", "100 Ohm", "350 Ohm", "R = (Vcc - Vf)/If = (9 - 2)/0.02 = 350 Ohm.", 2, "Model 2026", false, 40, "34", ContentLabel.AI_PRACTICE),
        QuestionEntity("q_ece_long_bjt", "ECE101", 2, "ece_u2", "BJT CE Characteristics & Thermal Runaway", "LONG", "Long Written Q(1): Sketch BJT Common-Emitter (CE) Input & Output Characteristics (Fig 7.2). Define Cutoff, Saturation, Active regions, beta = I_C/I_B, and Thermal Runaway.", null, null, null, null, "Active (EB fwd, CB rev) for amplifier; Cutoff/Saturation for switch; I_E = I_B + I_C; Thermal Runaway self-heating", "Master Book Chapter 7.2 (PDF p.38 / Book p.32) Fig 7.2.", 7, "Syllabus", false, 38, "32", ContentLabel.ORIGINAL_BOOK),
        QuestionEntity("q_ece_long_pn", "ECE101", 2, "ece_u2", "PN Junction Biasing & Resistance", "LONG", "Long Written Q(2): Explain PN Junction depletion region formation, Forward vs Reverse Biasing, Knee Voltage (0.7V Si / 0.3V Ge), and Static vs Dynamic Diode Resistance.", null, null, null, null, "Forward narrows depletion above 0.7V Si / 0.3V Ge; Reverse widens barrier; R_dc = V/I vs r_ac = dV/dI", "Master Book Chapter 7.2 (PDF p.38 / Book p.32).", 7, "Syllabus", false, 38, "32", ContentLabel.ORIGINAL_BOOK)
    )

    val answers = listOf(
        AnswerEntity(
            answerId = "ans_ece_2025_2a",
            questionId = "q_ece_2025_2a",
            subjectCode = "ECE101",
            stepByStepSolution = "Passive components cannot amplify power on their own and dissipate or store energy:\n1. Resistor (R, Ohm): Opposes current (V = I*R; R = rho*L/A). Types: Carbon film, metal film, wire-wound, LDR/potentiometer. Uses: Current limiting, voltage dividers, LED biasing.\n2. Capacitor (C, Farad): Stores energy in electric field (Q = C*V, C = eps*A/d). Types: Ceramic, electrolytic (polarized), film. Uses: DC blocking, rectifier filtering, RC timing.\n3. Inductor (L, Henry): Stores energy in magnetic field (v = L*di/dt). Types: Air-core, ferrite-core, toroidal. Uses: Chokes, SMPS power supplies, RF tuning.",
            finalAnswer = "R (V=IR, current control), C (Q=CV, E-field), L (v=L di/dt, B-field)",
            markingSchemeTip = "Draw standard IEEE/IEC symbols for fixed & variable R, C, and L alongside applications.",
            sourcePdfPage = 37,
            sourceBookPage = "31",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_2025_2b",
            questionId = "q_ece_2025_2b",
            subjectCode = "ECE101",
            stepByStepSolution = "1. MOSFET (Metal-Oxide-Semiconductor FET):\n• Voltage-controlled unipolar transistor with Gate, Drain, and Source terminals.\n• Insulated SiO2 gate gives ultra-high input impedance (~10^12 Ohm); V_GS creates/controls conductive channel.\n• Uses: Digital CMOS logic, SMPS fast switching, motor drivers (observe ESD strap precaution!).\n2. SCR (Silicon Controlled Rectifier):\n• 4-layer PNPN, 3-junction power semiconductor switch with Anode, Cathode, and Gate.\n• Forward-biased SCR remains OFF until a positive Gate trigger latches it ON; turns OFF only when Anode current falls below holding current I_H (commutation).\n• Uses: AC phase control, fan speed regulators, controlled rectifiers.",
            finalAnswer = "MOSFET = voltage-controlled (~10^12 Ohm Z_in); SCR = 4-layer PNPN latched power switch",
            markingSchemeTip = "Draw both symbols (MOSFET G-D-S vs SCR A-K-G) and state turn-on/turn-off control differences.",
            sourcePdfPage = 38,
            sourceBookPage = "32",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_2025_3a",
            questionId = "q_ece_2025_3a",
            subjectCode = "ECE101",
            stepByStepSolution = "1. Zener Breakdown (<6V): Heavily doped thin depletion layer breaks down via quantum tunneling under high E-field (negative temp coeff), unlike Avalanche breakdown (>6V, impact ionization).\n2. Shunt Regulator Working: Connect series current-limiting resistor R_s in series with unregulated DC input V_in, and reverse-biased Zener diode in parallel with load R_L.\n3. When V_in or R_L fluctuates, Zener current I_Z adjusts automatically so excess voltage drops across R_s and load voltage stays clamped at constant V_out = V_Z.",
            finalAnswer = "Constant V_out = V_Z across load",
            markingSchemeTip = "Always draw the series R_s + shunt reverse Zener symbol clearly and contrast <6V vs >6V breakdown.",
            sourcePdfPage = 40,
            sourceBookPage = "34",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_2025_3b",
            questionId = "q_ece_2025_3b",
            subjectCode = "ECE101",
            stepByStepSolution = "1. Axes Setup (Fig 7.1): Quadrant I = Forward Bias (+V in V, +I in mA); Quadrant III = Reverse Bias (-V in V, -I in uA).\n2. Forward Region: Current stays near zero until barrier/knee voltage V_gamma (0.7V for Si, 0.3V for Ge), then rises exponentially: I = I_s (e^(V/(n*V_T)) - 1).\n3. Reverse Region: Tiny microampere reverse saturation current I_s flows due to minority carriers until Breakdown Voltage V_BR, where reverse current rises sharply.",
            finalAnswer = "Forward knee = 0.7V (Si) / 0.3V (Ge); Reverse tiny I_s until V_BR",
            markingSchemeTip = "Clearly mark mA scale in Quad I vs uA scale in Quad III on the axes.",
            sourcePdfPage = 38,
            sourceBookPage = "32",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_2025_4ab",
            questionId = "q_ece_2025_4ab",
            subjectCode = "ECE101",
            stepByStepSolution = "(a) LED (Light Emitting Diode):\n• Direct-bandgap semiconductor (GaAs, GaP, InGaN) operated in forward bias.\n• Principle: Electroluminescence — injected electrons recombine with holes across bandgap E_g, emitting photons of energy h*f = E_g.\n• Series resistor R = (V_CC - V_F)/I_F prevents overcurrent burnout.\n\n(b) Photodiode vs LDR Comparison:\n• Biasing: Photodiode works in reverse bias (active PN junction); LDR (CdS) is non-polarized passive photoresistor.\n• Speed: Photodiode responds in nanoseconds (high-speed optical communication); LDR responds in milliseconds (slow).\n• Linearity: Photodiode photocurrent is highly linear with irradiance; LDR resistance drops non-linearly from MOhm (dark) to ~100 Ohm (bright).",
            finalAnswer = "LED = forward electroluminescence; Photodiode (ns, reverse) vs LDR (ms, passive R)",
            markingSchemeTip = "Include LED resistor formula R = (V_CC - V_F)/I_F and a 4-point Photodiode vs LDR table.",
            sourcePdfPage = 39,
            sourceBookPage = "33",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_2025_5ab",
            questionId = "q_ece_2025_5ab",
            subjectCode = "ECE101",
            stepByStepSolution = "(a) Active vs Passive Sensors (Transducers):\n• Active (Self-Generating): Produce electrical voltage/charge directly from physical input without external power supply. Examples: Thermocouple (Seebeck voltage), Piezoelectric crystal (charge on pressure), Solar cell.\n• Passive (Modulating): Change R, L, or C under physical stimulus and require an external excitation source. Examples: RTD (Pt100), Thermistor, LDR, Strain Gauge.\n\n(b) Common Actuators (Convert electrical control signal into mechanical/physical action):\n• Electromagnetic Relay: Energized coil moves armature contacts to switch high-power AC/DC loads safely.\n• Solenoid: Linear push/pull plunger actuation for valves & locks.\n• Motors: DC Motor (continuous variable speed), Stepper Motor (discrete digital steps), Servo Motor (closed-loop precision angle).",
            finalAnswer = "Active = self-generating (Thermocouple, Piezo); Passive = needs supply (RTD, LDR); Actuators = Relay, Stepper, Servo",
            markingSchemeTip = "For 14M, give 3 comparison points + 2 examples each for sensors, plus 3 actuator working notes.",
            sourcePdfPage = 39,
            sourceBookPage = "33",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_2025_6a",
            questionId = "q_ece_2025_6a",
            subjectCode = "ECE101",
            stepByStepSolution = "Half-Wave Rectifier uses 1 diode + step-down transformer + load R_L (Table 7.1, PDF p.38).\n• Positive half-cycle: Diode forward-biased -> conducts current through R_L.\n• Negative half-cycle: Diode reverse-biased -> blocks current (output = 0).\n• Key Metrics: V_dc = V_m/pi, I_rms = I_m/2, Maximum Efficiency eta_max = 40.6%, Ripple Factor gamma = 1.21, PIV = V_m, Ripple Frequency f_out = f_in.",
            finalAnswer = "eta = 40.6%, gamma = 1.21, PIV = V_m, f_out = f_in",
            markingSchemeTip = "Compare with Bridge Rectifier (81.2%, gamma = 0.48) for bonus clarity.",
            sourcePdfPage = 40,
            sourceBookPage = "34",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_2025_6b",
            questionId = "q_ece_2025_6b",
            subjectCode = "ECE101",
            stepByStepSolution = "Block Chain: [Temperature Sensor (NTC Thermistor / LM35)] -> [Signal Conditioning & Comparator / Op-Amp] -> [NPN BJT Driver (BC547) + Flyback Diode] -> [Electromagnetic Relay] -> [DC / AC Cooling Fan].\nWorking:\n1. As ambient temperature rises above preset threshold, LM35 voltage increases (10 mV/C) or NTC thermistor resistance drops.\n2. Comparator/voltage-divider drives BJT base above 0.7 V, saturating the transistor.\n3. Collector current energizes the Relay coil (with 1N4007 flyback diode protecting BJT from inductive kickback), closing NO contacts to turn the Fan ON automatically.",
            finalAnswer = "Sensor (LM35/Thermistor) -> Comparator/BJT Driver -> Relay (with flyback diode) -> Fan",
            markingSchemeTip = "Include the 1N4007 freewheeling/flyback diode across the relay coil for professional engineering polish!",
            sourcePdfPage = 40,
            sourceBookPage = "34",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_model_1",
            questionId = "q_ece_model_1",
            subjectCode = "ECE101",
            stepByStepSolution = "1. Circuit: 4 diodes (D1-D4) arranged in a closed bridge fed by AC secondary v = V_m sin(wt) (no center-tap required).\n• +ve half-cycle: D1 & D3 conduct; -ve half-cycle: D2 & D4 conduct in same load direction.\n2. DC & RMS Values:\n• I_dc = (1/pi) * integral_0^pi I_m sin(theta) d(theta) = 2*I_m / pi.\n• I_rms = sqrt( (1/pi) * integral_0^pi I_m^2 sin^2(theta) d(theta) ) = I_m / sqrt(2).\n3. Ripple Factor (gamma):\n• gamma = sqrt((I_rms / I_dc)^2 - 1) = sqrt((pi / (2*sqrt(2)))^2 - 1) = sqrt(1.2337 - 1) = 0.482.\n4. Maximum Rectification Efficiency (for R_f << R_L):\n• eta_max = P_dc / P_ac = (I_dc^2 * R_L) / (I_rms^2 * R_L) = (2/pi)^2 / (1/2) = 8 / pi^2 = 81.2%.\n5. PIV Rating = V_m (half of Center-Tap's 2*V_m!) and f_out = 2*f_in.",
            finalAnswer = "eta_max = 81.2%, gamma = 0.482, PIV = V_m, f_out = 2*f_in",
            markingSchemeTip = "Show both I_dc = 2I_m/pi and I_rms = I_m/sqrt(2) derivations before computing gamma and eta.",
            sourcePdfPage = 38,
            sourceBookPage = "32",
            contentLabel = ContentLabel.AI_PRACTICE
        ),
        AnswerEntity(
            answerId = "ans_ece_model_2",
            questionId = "q_ece_model_2",
            subjectCode = "ECE101",
            stepByStepSolution = "1. Circuit Diagram: Unregulated DC input V_in -> Series resistor R_s -> Node V_out -> [Reverse-biased Zener diode V_Z in parallel with Load R_L].\n2. Governing Equations:\n• Output clamped at V_out = V_Z.\n• Total input current I_s = (V_in - V_Z) / R_s = I_Z + I_L, where I_L = V_Z / R_L.\n3. Line & Load Regulation:\n• If V_in rises, I_s rises and extra current flows through Zener (I_Z increases), keeping V_L = V_Z constant.\n• If R_L decreases (I_L increases), I_Z drops by the same amount so I_s stays nearly fixed and V_out remains V_Z (valid as long as I_Z_min <= I_Z <= I_Z_max).",
            finalAnswer = "R_s drops (V_in - V_Z); Zener regulates V_out = V_Z via I_Z = I_s - I_L",
            markingSchemeTip = "Show both Line Regulation (varying V_in) and Load Regulation (varying R_L) cases.",
            sourcePdfPage = 38,
            sourceBookPage = "32",
            contentLabel = ContentLabel.AI_PRACTICE
        ),
        AnswerEntity(
            answerId = "ans_ece_long_bjt",
            questionId = "q_ece_long_bjt",
            subjectCode = "ECE101",
            stepByStepSolution = "1. Common-Emitter (CE) Input Curve (I_B vs V_BE at fixed V_CE): Resembles a forward-biased PN diode curve with cut-in ~0.7 V (Si).\n2. CE Output Curves (I_C vs V_CE for steps of I_B, Fig 7.2):\n• Cutoff Region (below I_B = 0): Both EB and CB junctions reverse-biased -> I_C ~ 0 (OFF switch).\n• Saturation Region (V_CE < 0.2 V knee): Both EB and CB junctions forward-biased -> maximum I_C (ON switch).\n• Active Region (flat horizontal portion): EB forward-biased, CB reverse-biased -> I_C = beta * I_B (linear amplifier).\n3. Current Relations: I_E = I_B + I_C; DC current gain beta = I_C / I_B; alpha = beta / (1 + beta).\n4. Thermal Runaway: Rise in junction temperature increases minority leakage I_CBO -> raises I_C -> more P_d = V_CE * I_C heat -> further temperature rise until transistor burns out unless stabilized by emitter resistor R_E.",
            finalAnswer = "Active (Amplifier), Cutoff/Saturation (Switch), beta = I_C/I_B, Thermal Runaway self-heating loop",
            markingSchemeTip = "Clearly shade Saturation (left of knee) and Cutoff (bottom) on Fig 7.2 CE output graph.",
            sourcePdfPage = 38,
            sourceBookPage = "32",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        ),
        AnswerEntity(
            answerId = "ans_ece_long_pn",
            questionId = "q_ece_long_pn",
            subjectCode = "ECE101",
            stepByStepSolution = "1. Depletion Region Formation: When P-type and N-type silicon are joined, majority holes diffuse to N-side and electrons to P-side, leaving behind immobile uncovered ions forming a charge-depleted barrier (V_B = 0.7 V Si, 0.3 V Ge).\n2. Forward Bias (+ to P, - to N): External voltage opposes V_B, narrowing depletion layer and allowing large mA current once V > V_gamma (0.7 V Si).\n3. Reverse Bias (- to P, + to N): External voltage aids V_B, widening depletion layer; only tiny minority leakage I_s (uA) flows until breakdown.\n4. Diode Resistances:\n• Static (DC) Resistance at operating point Q: R_dc = V / I.\n• Dynamic (AC) Resistance: r_ac = dV / dI = (n * V_T) / I (~26 mV / I_D at 300 K).",
            finalAnswer = "V_gamma = 0.7V (Si) / 0.3V (Ge); R_dc = V/I vs r_ac = dV/dI",
            markingSchemeTip = "Contrast narrow depletion layer in forward bias vs wide depletion layer in reverse bias.",
            sourcePdfPage = 38,
            sourceBookPage = "32",
            contentLabel = ContentLabel.ORIGINAL_BOOK
        )
    )

    // Complete 6 Practical & Workshop Manuals (PDF pp. 41-42 / Book pp. 35-36) — 17 Experiments
    val practicals = listOf(
        // BSC102P Physics Lab (5 Experiments)
        PracticalEntity("lab_p1", "BSC102", "BSC102P", "Engineering Physics Lab", 1, "Vernier Calipers Dimensions & Volume", "Measure internal/external diameter and depth of a hollow cylinder using Vernier Calipers.", "Vernier Calipers, hollow metallic cylinder.", "LC = 1 MSD - 1 VSD = 0.01 cm. Total reading = MSR + (VSR * LC) +/- Zero Error.", "1. Find LC and zero error.\n2. Grip outer cylinder lightly in lower jaws, record MSR & coinciding VSD.\n3. Measure inner diameter using upper jaws & depth using tail.", "Avoid excess jaw pressure; check parallax while reading Vernier coincidence.", "Q: What is LC of Vernier Calipers? A: 0.01 cm (0.1 mm).", 41, "35"),
        PracticalEntity("lab_p2", "BSC102", "BSC102P", "Engineering Physics Lab", 2, "Micrometer Screw Gauge Wire Diameter", "Determine the diameter and cross-sectional area of a thin metallic wire using Screw Gauge.", "Micrometer Screw Gauge, copper wire.", "LC = Pitch / Total Circular Scale Divisions = 1 mm / 100 = 0.01 mm.", "1. Note pitch and zero error.\n2. Place wire between anvil and spindle until ratchet clicks.\n3. Record PSR and CSR at two perpendicular orientations.", "Always rotate using the ratchet to avoid backlash error and wire compression.", "Q: Why use the ratchet? A: To apply uniform gentle pressure and prevent backlash error.", 41, "35"),
        PracticalEntity("lab_p3", "BSC102", "BSC102P", "Engineering Physics Lab", 3, "Young's Modulus by Searle's Apparatus", "Determine Young's modulus (Y) of a steel wire using Searle's double-wire apparatus.", "Searle's apparatus, slotted weights (0.5 kg), micrometer, meter scale.", "Y = (M g L) / (pi r^2 l) within elastic proportional limit.", "1. Remove kinks with initial dead load.\n2. Add 0.5 kg loads step-by-step and level spirit bubble using micrometer.\n3. Record extension while loading and unloading.", "Take average of loading & unloading readings to check elastic recovery.", "Q: Why two wires in Searle's setup? A: Reference wire compensates for temperature & rigid support yield.", 41, "35"),
        PracticalEntity("lab_p4", "BSC102", "BSC102P", "Engineering Physics Lab", 4, "Coefficient of Viscosity by Stokes' Method", "Find coefficient of viscosity (eta) of glycerin by dropping steel balls and measuring terminal velocity.", "Tall glass jar with glycerin, steel balls, stopwatch, screw gauge.", "At terminal velocity v_t, downward weight = upward buoyancy + Stokes viscous drag 6*pi*eta*r*v_t.", "1. Measure ball radius r with screw gauge.\n2. Drop ball gently near center.\n3. Time steady fall between two lower marks separated by distance d.", "Drop near jar axis away from walls and start timing after reaching terminal speed.", "Q: How does glycerin viscosity change if heated? A: It decreases.", 41, "35"),
        PracticalEntity("lab_p5", "BSC102", "BSC102P", "Engineering Physics Lab", 5, "Velocity of Sound by Resonance Tube", "Determine speed of sound in air at room temperature using a resonance tube and tuning fork.", "Resonance tube with water reservoir, tuning forks, rubber pad, thermometer.", "First resonance l1 ~ lambda/4, second resonance l2 ~ 3*lambda/4 => lambda = 2(l2 - l1) cancelling end-correction.", "1. Strike fork on rubber pad and hold horizontally over tube.\n2. Lower water slowly to locate loudest fundamental sound l1.\n3. Lower further to locate second resonance l2 and calculate v = 2*n*(l2 - l1).", "Never hit the tuning fork on a hard table; measure room temperature.", "Q: Why subtract l1 from l2? A: To eliminate end-correction e = 0.3d.", 41, "35"),

        // BSC103P Chemistry Lab (4 Experiments)
        PracticalEntity("lab_c1", "BSC103", "BSC103P", "Engineering Chemistry Lab", 1, "Qualitative Inorganic Salt Analysis", "Identify one acid radical (anion) and one basic radical (cation) in the given inorganic salt.", "Test tubes, Bunsen burner, H2SO4, NH4OH, K2CrO4, BaCl2, AgNO3.", "Systematic dry heat tests and wet group reagent precipitation identify ions selectively.", "1. Perform physical & dry heating tests.\n2. Test dilute/conc H2SO4 for anions (CO3^2-, Cl-, SO4^2-).\n3. Analyze Groups 0-VI in original solution for cations.", "Wear lab goggles; heat test tubes pointing away from yourself and neighbors.", "Q: Group reagent for Group I cations? A: Dilute HCl.", 41, "35"),
        PracticalEntity("lab_c2", "BSC103", "BSC103P", "Engineering Chemistry Lab", 2, "Electrochemical Equivalent (ECE) of Copper", "Determine ECE (Z) of Copper using a copper voltameter and DC supply.", "Copper voltameter, CuSO4 solution, copper plates, ammeter, rheostat, stopwatch, balance.", "Faraday 1st Law: W = Z * I * t => Z = W / (I * t).", "1. Clean, dry, and weigh cathode copper plate (W1).\n2. Pass steady current I = 1.5 A for 30 minutes.\n3. Wash cathode with water/alcohol, dry gently, and weigh W2.", "Keep current constant with rheostat and do not rub off deposited copper.", "Q: Theoretical ECE of Copper? A: 31.75 / 96500 = 0.000329 g/C.", 41, "35"),
        PracticalEntity("lab_c3", "BSC103", "BSC103P", "Engineering Chemistry Lab", 3, "Percentage of Iron by KMnO4 Titration", "Estimate % Fe in a sample using standard KMnO4 redox titration.", "Burette, pipette, conical flask, KMnO4, Mohr's salt / Fe sample, dil H2SO4.", "KMnO4 acts as a self-indicator oxidizing Fe2+ to Fe3+ in acidic H2SO4 medium.", "1. Rinse and fill burette with KMnO4.\n2. Pipette 20 mL Fe2+ solution + equal volume dil H2SO4.\n3. Titrate until permanent pale pink endpoint appears.", "Read upper meniscus for dark purple KMnO4; never use HCl instead of H2SO4.", "Q: Why is no external indicator needed? A: KMnO4 is a self-indicator.", 41, "35"),
        PracticalEntity("lab_c4", "BSC103", "BSC103P", "Engineering Chemistry Lab", 4, "Preparation of Bakelite Polymer", "Synthesize Phenol-Formaldehyde thermosetting resin (Bakelite) in the lab.", "Beaker, glass rod, phenol, 40% formalin, glacial acetic acid, conc HCl.", "Condensation polymerization between phenol and formaldehyde yields cross-linked Bakelite.", "1. Mix glacial acetic acid, formalin, and phenol in beaker.\n2. Carefully add few drops of conc HCl in fume hood.\n3. Stir until pink solid mass forms; wash and dry.", "Perform under fume hood; phenol causes chemical burns on skin.", "Q: Is Bakelite thermoplastic or thermosetting? A: Thermosetting (cross-linked).", 41, "35"),

        // ECE101P ECE Workshop & Devices Lab (5 Experiments)
        PracticalEntity("lab_e1", "ECE101", "ECE101P", "ECE Components & Devices Lab", 1, "Passive Component Testing & CRO/LCR", "Identify R/L/C values via color codes and verify using Digital Multimeter, LCR meter & CRO.", "Assorted resistors, capacitors, inductors, DMM, LCR meter, Function Generator, CRO.", "4-band color code gives nominal R; DMM verifies actual resistance within tolerance band.", "1. Decode 5 resistors by color bands.\n2. Measure exact R, L, C on DMM/LCR.\n3. Feed 1 kHz sine wave from Function Generator to CRO and measure Vpp & T.", "Discharge electrolytic capacitors before measuring on LCR/DMM.", "Q: Tolerance of Gold band? A: +/- 5%.", 41, "35"),
        PracticalEntity("lab_e2", "ECE101", "ECE101P", "ECE Components & Devices Lab", 2, "PCB Soldering, Desoldering & ESD Safety", "Solder and desolder resistors and IC sockets cleanly on a copper-clad Vero/PCB board.", "25W-35W Soldering iron (300-350 C), 60/40 Sn-Pb solder, flux, desoldering pump, ESD wrist strap.", "Clean oxidized copper pads with flux so eutectic solder wets joints into shiny volcano cones.", "1. Wear ESD strap and tin iron tip.\n2. Heat both component lead & PCB pad for 2 seconds, feed solder, remove solder then iron.\n3. Inspect for shiny concave joints; practice wick/pump desoldering.", "Avoid cold matte joints and overheating delicate PCB copper tracks.", "Q: Ideal soldering iron tip temperature? A: 300-350 C.", 42, "36"),
        PracticalEntity("lab_e3", "ECE101", "ECE101P", "ECE Components & Devices Lab", 3, "PN Junction & Zener Diode V-I Curves", "Plot forward/reverse V-I curves of Si diode (1N4007) and Zener voltage regulator (5.1V).", "1N4007 Si diode, 5.1V Zener diode, 0-30V DC RPS, milliammeter, voltmeter, 1k resistor.", "Si conducts steeply past 0.7V forward; Zener maintains constant Vz in reverse breakdown.", "1. Connect series 1k protective resistor.\n2. Sweep forward voltage 0 to 1.0V in 0.1V steps.\n3. Flip Zener diode in reverse bias and record breakdown knee near 5.1V.", "Never omit series current-limiting resistor in reverse Zener breakdown.", "Q: How does Zener diode differ from ordinary PN diode? A: Heavily doped to operate safely in reverse breakdown.", 42, "36"),
        PracticalEntity("lab_e4", "ECE101", "ECE101P", "ECE Components & Devices Lab", 4, "Half-Wave & Bridge Rectifier with C-Filter", "Assemble HWR and Bridge Rectifier with and without 100 uF capacitor filter on CRO.", "Step-down transformer (12-0-12V), 4x 1N4007 diodes, 1k load resistor, 100 uF capacitor, CRO.", "Capacitor charges to Vm and discharges slowly through R_L, drastically lowering ripple.", "1. Build HWR & observe half-wave pulse on CRO.\n2. Build 4-diode Bridge & observe full-wave rectified wave.\n3. Connect 100 uF electrolytic cap (mind polarity!) and note flat DC waveform.", "Check electrolytic capacitor + / - polarity carefully before powering on!", "Q: Ripple frequency of a 50 Hz Bridge Rectifier? A: 100 Hz (2 * f_in).", 42, "36"),
        PracticalEntity("lab_e5", "ECE101", "ECE101P", "ECE Components & Devices Lab", 5, "BJT CE Characteristics & Automatic LDR Street Light", "Plot BJT CE output curves and test an automatic dark-sensing LDR street light circuit.", "BC547 NPN transistor, LDR, 10k pot, white LED, 9V RPS, breadboard, multimeters.", "At darkness LDR resistance exceeds ~50kOhm, raising base bias above 0.7V to switch BC547 ON.", "1. Trace Ic vs Vce at Ib = 20 uA, 40 uA.\n2. Wire LDR + 10k divider to BC547 base and LED at collector.\n3. Cover LDR with hand to verify automatic LED illumination.", "Verify BC547 pinout (C-B-E) before applying supply.", "Q: What happens to LDR resistance in bright sunlight? A: It drops sharply.", 42, "36"),

        // Remaining 3 Lab Courses (PDF p. 42 / Book p. 36)
        PracticalEntity("lab_comm1", "BSC104P", "BSC104P", "Communication Skills Lab", 1, "LSRW Phonetics, GD & Technical Report", "Practice Listening, Speaking, Reading & Writing drills, 44 English Phonemes, Group Discussions & Lab Reports.", "Audio workstation, headset, technical prompt sheets.", "Clear technical articulation, active listening, and structured lab documentation.", "1. Practice vowel/consonant phonetic stress.\n2. Conduct 10-min mock Group Discussion on Engineering Ethics.\n3. Draft formal technical report & resume.", "Maintain eye contact and formal engineering vocabulary.", "Q: What are the 4 pillars of LSRW? A: Listening, Speaking, Reading, Writing.", 42, "36"),
        PracticalEntity("lab_it1", "CSE101P", "CSE101P", "IT Skills Lab", 1, "PC Hardware, OS, Office Suite & HTML/CSS Web Page", "Master Units 1-5: Computer hardware/BIOS, Linux/Windows shell, Word/Excel/PPT & HTML5/CSS3 page.", "Desktop PC, LibreOffice / MS Office, Web browser & text editor.", "Structured HTML5 tags + CSS styling paired with spreadsheet formula automation.", "1. Assemble/identify RAM, CPU, SSD & OS commands.\n2. Create Excel grade sheet with SUM/AVERAGE/IF.\n3. Code responsive HTML5 student profile styled with CSS3.", "Back up files regularly and validate HTML tag closures.", "Q: Which tag defines hyperlink in HTML? A: <a href='...'>.", 42, "36"),
        PracticalEntity("lab_cad1", "CSE103P", "CSE103P", "Engineering Graphics & CAD Lab", 1, "Orthographic, Isometric & AutoCAD 2D Primitives", "Construct geometric tangents/conics, First-Angle Orthographic & Isometric views on sheet and AutoCAD.", "Drawing board, mini-drafter, A2 sheets, AutoCAD workstation.", "First-angle projection places Front View above Top View; Isometric uses 30-degree axes.", "1. Practice LINE, CIRCLE, TRIM, OFFSET, DIM commands in AutoCAD.\n2. Draw First-Angle Orthographic views of stepped block.\n3. Construct Isometric projection at 30 deg angles.", "Use proper line weights (thick visible, dashed hidden, chain center).", "Q: Standard angle for Isometric projection axes? A: 30 degrees to horizontal.", 42, "36")
    )

    // Chapter 9 Comprehensive Viva Question Bank (Exact 14 Q&As from PDF p. 43 / Book p. 37)
    val vivas = listOf(
        VivaEntity("v1", "BSC101", "THEORY", "What is a singular matrix?", "A square matrix with |A| = 0 (non-invertible).", "Matrices", 43, "37"),
        VivaEntity("v2", "BSC101", "THEORY", "What is d/dx (ln x)?", "1/x.", "Differential Calculus", 43, "37"),
        VivaEntity("v3", "BSC101", "THEORY", "What is LIATE?", "Priority order (Logarithmic, Inverse trig, Algebraic, Trig, Exponential) for choosing u in integration by parts.", "Integral Calculus", 43, "37"),
        VivaEntity("v4", "BSC102", "BSC102P", "What is the least count of a standard Vernier caliper and screw gauge?", "0.01 cm (0.1 mm) and 0.01 mm respectively.", "Measurements", 43, "37"),
        VivaEntity("v5", "BSC102", "THEORY", "What is population inversion?", "Having more atoms in the excited state than the ground state (N2 > N1), essential for LASER.", "LASER", 43, "37"),
        VivaEntity("v6", "BSC103", "BSC103P", "State Faraday's 1st law.", "Mass deposited W proportional to Q (W = ZIt).", "Electrochemistry", 43, "37"),
        VivaEntity("v7", "BSC103", "THEORY", "Why is COD > BOD?", "COD oxidizes both biodegradable and non-biodegradable organic matter.", "Environment", 43, "37"),
        VivaEntity("v8", "BSC103", "THEORY", "What is vulcanization?", "Heating natural rubber with 3-5% sulphur to add S-S cross-links.", "Polymers", 43, "37"),
        VivaEntity("v9", "ECE101", "ECE101P", "Why is Zener diode always operated in reverse bias?", "Its sharp, stable breakdown voltage V_Z regulates voltage without damage.", "Zener Diode", 43, "37"),
        VivaEntity("v10", "ECE101", "ECE101P", "Which rectifier has the lowest ripple factor?", "Bridge rectifier with capacitor filter.", "Rectifiers", 43, "37"),
        VivaEntity("v11", "ECE101", "ECE101P", "What is the difference between BJT and MOSFET?", "BJT is current-controlled; MOSFET is voltage-controlled with very high input impedance.", "Transistors", 43, "37"),
        VivaEntity("v12", "CSE101P", "CSE101P", "Expand IaaS, PaaS, SaaS.", "Infrastructure, Platform, Software as a Service.", "Cloud Computing", 43, "37"),
        VivaEntity("v13", "CSE103P", "CSE103P", "In First-Angle Projection, where is the Top View placed?", "Below the Front View.", "CAD Graphics", 43, "37"),
        VivaEntity("v14", "BSC104P", "BSC104P", "What are Kinesics?", "Body language (posture, gestures, eye contact, facial expressions).", "Communication Skills", 43, "37")
    )
}
