package com.example.data.local

import com.example.data.model.DisasterGuide
import com.example.data.model.DisasterType
import com.example.data.model.EmergencyNumber
import com.example.data.model.FirstAidTopic

object OfflineGuideCatalog {

    val emergencyNumbers: List<EmergencyNumber> = listOf(
        EmergencyNumber(
            id = "112",
            number = "112",
            title = "National Emergency Response",
            subtitle = "Unified Police, Fire, Medical & Rescue (India / EU Standard)",
            category = "Primary SOS",
            isPrimary = true
        ),
        EmergencyNumber(
            id = "1078",
            number = "1078",
            title = "NDMA Disaster Helpline",
            subtitle = "National Disaster Management Authority Control Room",
            category = "Disaster Relief",
            isPrimary = true
        ),
        EmergencyNumber(
            id = "108",
            number = "108",
            title = "Emergency Medical & Ambulance",
            subtitle = "24x7 Trauma, Cardiac & Rescue Ambulance",
            category = "Medical"
        ),
        EmergencyNumber(
            id = "100",
            number = "100",
            title = "Police Control Room",
            subtitle = "Law enforcement & immediate security assistance",
            category = "Police"
        ),
        EmergencyNumber(
            id = "101",
            number = "101",
            title = "Fire & Rescue Brigade",
            subtitle = "Fire suppression, structural collapse & HazMat",
            category = "Fire"
        ),
        EmergencyNumber(
            id = "1070",
            number = "1070",
            title = "State Emergency Operations",
            subtitle = "Toll-free state flood & cyclone relief helpline",
            category = "Disaster Relief"
        ),
        EmergencyNumber(
            id = "1091",
            number = "1091",
            title = "Women Safety Helpline",
            subtitle = "24-hour emergency protection & rescue",
            category = "Helpline"
        ),
        EmergencyNumber(
            id = "1098",
            number = "1098",
            title = "Childline Emergency",
            subtitle = "Immediate assistance for children in distress",
            category = "Helpline"
        )
    )

    val disasterGuides: List<DisasterGuide> = listOf(
        DisasterGuide(
            type = DisasterType.EARTHQUAKE,
            headline = "Drop, Cover, and Hold On",
            riskSummary = "Sudden ground shaking can collapse weak masonry, shatter glass, and rupture gas or power lines without warning.",
            beforeSteps = listOf(
                "Anchor tall bookshelves, water heaters, and heavy appliances to wall studs.",
                "Identify safe spots in each room: under a sturdy desk or against an interior load-bearing wall away from windows.",
                "Keep sturdy shoes and a flashlight beside your bed in case glass shatters at night.",
                "Know how to shut off your main gas, water, and electricity valves."
            ),
            duringSteps = listOf(
                "DROP onto your hands and knees immediately so shaking cannot knock you down.",
                "COVER your head and neck with your arms and shelter under a sturdy table or desk.",
                "HOLD ON until shaking stops completely. Stay inside until it is safe to exit.",
                "If outdoors, move quickly to an open clearing away from buildings, trees, streetlights, and utility wires.",
                "If driving, pull over safely away from bridges, overpasses, and power lines; stay inside."
            ),
            afterSteps = listOf(
                "Expect strong aftershocks; drop and cover again if shaking resumes.",
                "Check yourself and nearby people for injuries before moving.",
                "Inspect for gas odors, sparks, or structural cracks. If you smell gas, evacuate immediately.",
                "Use text messages or Disaster Shield check-ins instead of voice calls to keep lines clear for 112."
            ),
            avoidList = listOf(
                "Do NOT stand in doorways (modern doorways are no stronger than walls).",
                "Do NOT use elevators during or immediately after an earthquake.",
                "Do NOT run outside while debris and glass may be falling."
            )
        ),
        DisasterGuide(
            type = DisasterType.FLOOD,
            headline = "Turn Around, Don't Drown",
            riskSummary = "Just 15 cm (6 inches) of fast-moving water can knock an adult off their feet; 30 cm can sweep away most cars.",
            beforeSteps = listOf(
                "Elevate electrical panels, breakers, and essential documents in waterproof pouches.",
                "Store emergency drinking water (4 liters per person per day for 3 days).",
                "Identify the fastest route to higher ground or designated local relief shelters.",
                "Clear roof gutters and storm drains around your home before heavy monsoon rains."
            ),
            duringSteps = listOf(
                "Evacuate immediately to higher ground if local authorities issue a flash flood order.",
                "Disconnect main electricity and gas only if you can do so safely while standing on dry ground.",
                "Move to the highest floor or roof if water enters the building — avoid closed attics where water can trap you.",
                "Wear bright clothing and carry a whistle or flashlight to signal rescuers."
            ),
            afterSteps = listOf(
                "Wait for official all-clear before returning home; floodwaters often hide downed power lines.",
                "Boil tap water or use sealed bottled water until authorities confirm supply safety.",
                "Discard food, medicine, or cosmetics touched by floodwater due to sewage and chemical contamination."
            ),
            avoidList = listOf(
                "NEVER walk, swim, or drive through flooded roads or moving water.",
                "Do NOT touch wet electrical switches or appliances while standing in water.",
                "Do NOT allow children to play near storm drains or swollen streams."
            )
        ),
        DisasterGuide(
            type = DisasterType.CYCLONE,
            headline = "Secure Shelter & Eye-of-Storm Caution",
            riskSummary = "Extreme winds, flying debris, storm surges, and torrential rain cause widespread power loss and coastal flooding.",
            beforeSteps = listOf(
                "Board up glass windows or tape shatter-resistant film; trim weak tree branches near roofs.",
                "Charge all phones, power banks, and emergency lanterns while grid power is still stable.",
                "Fuel vehicles and withdraw small cash denominations in case ATMs go offline.",
                "Follow verified IMD / NDMA cyclone track bulletins and evacuate coastal zones early."
            ),
            duringSteps = listOf(
                "Stay indoors in an interior windowless room, hallway, or reinforced ground-floor closet.",
                "Keep listening to battery radio or cached offline alerts for official updates.",
                "If the wind suddenly drops and skies clear, it may be the EYE of the cyclone — violent winds from the opposite direction will strike shortly."
            ),
            afterSteps = listOf(
                "Stay inside until officials announce the storm has fully passed.",
                "Watch carefully for dangling power cables, broken glass, snakes, and weakened trees.",
                "Check on elderly neighbors and send a Family Safety check-in once signal returns."
            ),
            avoidList = listOf(
                "Do NOT go outside during the calm eye of the storm.",
                "Do NOT shelter in sheds, mobile structures, or under tall trees.",
                "Do NOT operate fuel generators indoors (deadly carbon monoxide risk)."
            )
        ),
        DisasterGuide(
            type = DisasterType.LANDSLIDE,
            headline = "Watch Slopes, Move Perpendicular",
            riskSummary = "Heavy rain or tremors destabilize hillsides, triggering rapid mudflows and rockfalls with little lead time.",
            beforeSteps = listOf(
                "Watch for warning signs: new cracks in plaster/foundations, tilting fences, or sudden muddy springs.",
                "Never build or camp directly beneath steep, saturated embankments or drainage channels.",
                "Keep an emergency go-bag packed near the exit during prolonged mountain rainfall."
            ),
            duringSteps = listOf(
                "Listen for unusual rumbling, cracking trees, or knocking boulders — move immediately.",
                "Evacuate perpendicular to the landslide path (away from the valley floor) toward stable high ground.",
                "If escape is impossible, curl into a tight ball and shield your head with your arms."
            ),
            afterSteps = listOf(
                "Stay away from the slide area; secondary slides frequently follow within hours.",
                "Report broken utility lines, blocked highways, and trapped persons to 112 immediately.",
                "Check foundations and retaining walls before re-entering hillside buildings."
            ),
            avoidList = listOf(
                "Do NOT cross flowing mud streams or bridges over debris-filled ravines.",
                "Do NOT return to retrieve belongings while slope rain continues."
            )
        ),
        DisasterGuide(
            type = DisasterType.FOREST_FIRE,
            headline = "Evacuate Early, Stay Low Against Smoke",
            riskSummary = "Wildfires spread faster uphill and in dry winds; superheated smoke can incapacitate faster than flames.",
            beforeSteps = listOf(
                "Create a 10-meter defensible space around structures free of dry leaves, firewood, and brush.",
                "Keep N95/KN95 masks and goggles in your go-bag to protect lungs and eyes from heavy ash.",
                "Plan at least two evacuation routes away from dense timber."
            ),
            duringSteps = listOf(
                "Leave immediately when evacuation is advised; close all doors, vents, and windows before departing.",
                "Wear long-sleeved cotton or wool clothing (avoid synthetics that melt in heat).",
                "If trapped in smoke, stay low to the ground and breathe through a damp cloth.",
                "If inside a car, keep windows closed, vents on recirculate, headlights on, and drive slowly."
            ),
            afterSteps = listOf(
                "Do not re-enter burned areas until fire brigades declare them extinguished.",
                "Watch for smoldering root holes and unstable fire-weakened trees.",
                "Check air quality advisories before prolonged outdoor exertion."
            ),
            avoidList = listOf(
                "NEVER attempt to outrun a fast-moving fire uphill.",
                "Do NOT wear polyester or nylon fabrics near heat."
            )
        ),
        DisasterGuide(
            type = DisasterType.HEAVY_RAIN,
            headline = "Drainage Safety & Lightning Protection",
            riskSummary = "Cloudbursts and severe thunderstorms cause sudden urban waterlogging, electrocution hazards, and lightning strikes.",
            beforeSteps = listOf(
                "Unplug sensitive electronics during intense lightning storms.",
                "Avoid parking vehicles in underground basements prone to flash inundation.",
                "Keep waterproof footwear and rain gear accessible."
            ),
            duringSteps = listOf(
                "Follow the 30-30 Lightning Rule: if thunder follows lightning within 30 seconds, stay indoors for 30 minutes after the last thunder.",
                "Stay away from metal poles, open fields, solitary trees, and water bodies.",
                "Avoid walking near submerged streetlights, transformer boxes, or open manholes."
            ),
            afterSteps = listOf(
                "Inspect standing water for electrical hazards before wading.",
                "Drain stagnant containers around your home to prevent waterborne disease outbreaks."
            ),
            avoidList = listOf(
                "Do NOT shelter under isolated tall trees during thunderstorms.",
                "Do NOT drive rapidly through deep puddles (hydroplaning and engine stall risk)."
            )
        )
    )

    val firstAidTopics: List<FirstAidTopic> = listOf(
        FirstAidTopic(
            id = "cpr",
            title = "CPR & Unresponsive Victim",
            urgency = "LIFE-THREATENING",
            summary = "Use when a person is unresponsive and not breathing normally (or only gasping).",
            steps = listOf(
                "1. Check Scene Safety: ensure no live wires, traffic, or falling debris.",
                "2. Tap shoulders firmly and shout 'Are you okay?'. Call 112 immediately and put phone on speaker.",
                "3. Check breathing for no more than 10 seconds.",
                "4. Push Hard & Fast: Place heel of one hand on center of chest, lock fingers with other hand, and push down 5–6 cm at 100–120 compressions/min (beat of 'Stayin' Alive').",
                "5. Allow full chest recoil after each compression; continue until help or an AED arrives."
            ),
            doNotDo = listOf(
                "Do NOT delay chest compressions searching for a faint pulse if they aren't breathing.",
                "Do NOT bend your elbows while compressing."
            )
        ),
        FirstAidTopic(
            id = "bleeding",
            title = "Severe Bleeding Control",
            urgency = "CRITICAL",
            summary = "Stop life-threatening arterial or deep wound blood loss within minutes.",
            steps = listOf(
                "1. Protect yourself with gloves or a clean plastic bag if available.",
                "2. Apply firm, continuous DIRECT PRESSURE over the wound using clean gauze or cloth.",
                "3. If blood soaks through, add MORE cloth on top — do NOT remove the first layer.",
                "4. If bleeding is from a limb and direct pressure fails to stop massive spurting, apply a tourniquet 5–7 cm above the wound (never on a joint) and note the exact time applied.",
                "5. Keep the person warm and lying flat while awaiting 108/112 ambulance."
            ),
            doNotDo = listOf(
                "Do NOT remove embedded objects (knives, glass, rebar) — pack padding around them instead.",
                "Do NOT loosen a tourniquet once tightened."
            )
        ),
        FirstAidTopic(
            id = "burns",
            title = "Burns & Scalds Care",
            urgency = "URGENT",
            summary = "Immediate cooling prevents deeper tissue damage and shock.",
            steps = listOf(
                "1. Stop the burning source safely; smother flames or move away from steam/chemicals.",
                "2. Cool the burn under COOL (not ice-cold) running water for at least 15–20 minutes.",
                "3. Gently remove watches, rings, or non-sticking clothing before swelling begins.",
                "4. Cover loosely with clean cling film or sterile non-fluffy dressing."
            ),
            doNotDo = listOf(
                "NEVER apply ice, butter, toothpaste, oil, or turmeric to a burn.",
                "Do NOT pop blisters or peel away clothing stuck to burned skin."
            )
        ),
        FirstAidTopic(
            id = "fractures",
            title = "Fractures & Spinal Precautions",
            urgency = "URGENT",
            summary = "Immobilize broken bones to prevent nerve, vessel, or spinal cord injury.",
            steps = listOf(
                "1. Keep the injured limb completely still; support above and below the fracture.",
                "2. Splint using padded rigid boards, rolled newspapers, or magazines tied firmly (not cutting off circulation).",
                "3. Apply a wrapped ice pack to reduce swelling.",
                "4. If head, neck, or back injury is suspected (fall/debris), stabilize the head inline and do NOT move the person unless immediate fire/collapse threatens."
            ),
            doNotDo = listOf(
                "Do NOT try to push a protruding bone back in or straighten a deformed joint.",
                "Do NOT move someone with suspected spinal trauma."
            )
        ),
        FirstAidTopic(
            id = "choking",
            title = "Choking (Airway Obstruction)",
            urgency = "LIFE-THREATENING",
            summary = "Rapid intervention when a conscious person cannot cough, speak, or breathe.",
            steps = listOf(
                "1. Ask 'Are you choking?'. If they cannot speak or cough forcefully, act immediately.",
                "2. Deliver 5 firm back blows between the shoulder blades with the heel of your hand.",
                "3. Follow with 5 abdominal thrusts (Heimlich): stand behind, place fist just above navel, pull inward and upward sharply.",
                "4. Alternate 5 back blows and 5 thrusts until object clears or person becomes unresponsive (then start CPR)."
            ),
            doNotDo = listOf(
                "Do NOT perform abdominal thrusts on infants under 1 year (use chest thrusts + back slaps).",
                "Do NOT reach blindly into the throat with fingers."
            )
        ),
        FirstAidTopic(
            id = "heatstroke",
            title = "Heatstroke & Dehydration",
            urgency = "URGENT",
            summary = "Core body temperature above 40°C causes confusion, hot skin, and organ failure.",
            steps = listOf(
                "1. Move person immediately into shade or an air-conditioned shelter.",
                "2. Loosen outer clothing and cool rapidly: wet skin with cool water, fan vigorously, place cold wet cloths on neck, armpits, and groin.",
                "3. If fully alert and not vomiting, give small sips of ORS (Oral Rehydration Solution) or cool water.",
                "4. Call 108/112 if confused, fainting, or seizing."
            ),
            doNotDo = listOf(
                "Do NOT force fluids into a drowsy or unconscious person.",
                "Do NOT give alcohol or heavily caffeinated drinks."
            )
        ),
        FirstAidTopic(
            id = "snakebite",
            title = "Snakebite Emergency Protocol",
            urgency = "CRITICAL",
            summary = "Common during floods and cyclones when snakes seek higher dry ground.",
            steps = listOf(
                "1. Move victim safely away from the snake; keep them calm and completely still to slow venom spread.",
                "2. Immobilize the bitten limb at or slightly below heart level with a loose splint.",
                "3. Remove rings, bangles, and tight shoes near the bite before swelling occurs.",
                "4. Transport rapidly to the nearest government hospital stocked with polyvalent anti-venom."
            ),
            doNotDo = listOf(
                "NEVER cut the wound, suck out venom, or apply tight tourniquets.",
                "Do NOT waste time seeking traditional healers — anti-venom is the only cure."
            )
        ),
        FirstAidTopic(
            id = "electric_shock",
            title = "Electric Shock & Downed Wires",
            urgency = "LIFE-THREATENING",
            summary = "Frequent during urban flooding and cyclone power-line damage.",
            steps = listOf(
                "1. NEVER touch the victim while they may still be in contact with the electrical source.",
                "2. Turn off main power breaker immediately or call utility/112 for high-voltage lines.",
                "3. If safe and low-voltage, push the wire away using a completely DRY wooden broom handle or rubber mat.",
                "4. Once clear, check breathing and begin CPR if unresponsive; treat electrical entry/exit burns."
            ),
            doNotDo = listOf(
                "Do NOT approach downed high-voltage cables within 10 meters.",
                "Do NOT use damp wood or metal objects to move wires."
            )
        )
    )

    val defaultPreparednessItems: List<PreparednessItemEntity> = listOf(
        PreparednessItemEntity(category = "Water & Food", title = "Drinking Water (3-Day Supply)", detail = "At least 4 liters per person per day in sealed containers", isChecked = false),
        PreparednessItemEntity(category = "Water & Food", title = "Non-Perishable Rations & ORS", detail = "Ready-to-eat biscuits, dry nuts, canned food, and Oral Rehydration Salts", isChecked = false),
        PreparednessItemEntity(category = "Power & Light", title = "20,000mAh Power Bank (Charged)", detail = "Keep charged with multi-device USB cables for emergency SOS", isChecked = false),
        PreparednessItemEntity(category = "Power & Light", title = "LED Flashlight & Extra Batteries", detail = "Avoid candles due to gas-leak explosion risk", isChecked = false),
        PreparednessItemEntity(category = "Medical & Hygiene", title = "First Aid & Trauma Kit", detail = "Sterile gauze, antiseptic, bandages, pain relievers, 7-day prescriptions", isChecked = false),
        PreparednessItemEntity(category = "Medical & Hygiene", title = "N95 Masks & Whistle", detail = "Dust/smoke protection and high-decibel whistle to signal rescuers", isChecked = false),
        PreparednessItemEntity(category = "Documents & Cash", title = "Waterproof Document Pouch", detail = "ID cards, medical records, insurance, and emergency cash in small notes", isChecked = false),
        PreparednessItemEntity(category = "Documents & Cash", title = "Family Meeting Point Agreed", detail = "Everyone knows primary & backup shelters if cellular networks fail", isChecked = false)
    )
}
