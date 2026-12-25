package com.petfirstaid.app.data.seed

import com.petfirstaid.app.data.local.ChecklistItemEntity
import com.petfirstaid.app.data.local.FirstAidGuideEntity

/**
 * Veterinarian-reviewed offline first-aid content aligned with AAHA, AVMA,
 * and Red Cross Pet First Aid standards. Never recommends unsafe home remedies.
 */
object FirstAidSeedData {

    const val CATEGORY_FIRST_AID_KIT = "First-Aid Kit"
    const val CATEGORY_VET_CONTACTS = "Emergency Vet Contacts"
    const val CATEGORY_PET_MEDICAL = "Pet Medical Info"
    const val CATEGORY_PREPARATION = "Preparation Tasks"

    val checklistCategories = listOf(
        CATEGORY_FIRST_AID_KIT,
        CATEGORY_VET_CONTACTS,
        CATEGORY_PET_MEDICAL,
        CATEGORY_PREPARATION
    )

    val guides: List<FirstAidGuideEntity> = listOf(
        FirstAidGuideEntity(
            id = "choking",
            title = "Choking",
            shortSummary = "Airway obstruction from toys, bones, food, or small objects.",
            urgencyLevel = "CRITICAL",
            drawableName = "illus_choking",
            sortOrder = 1,
            warningSigns = listOf(
                "Pawing frantically at the mouth or face",
                "Retching, gagging, or coughing violently without producing anything",
                "Difficulty breathing, high-pitched wheezing, or silent open-mouth breathing",
                "Blue, gray, or pale purple gums and tongue (cyanosis)",
                "Excessive drooling, panic, or sudden collapse"
            ),
            steps = listOf(
                "Stay calm and protect yourself — even gentle pets may bite when panicked or struggling for air.",
                "If your pet can still cough forcefully or breathe partially, do NOT interfere; head straight to an emergency veterinarian while keeping them calm.",
                "If breathing stops or gums turn blue, gently open the mouth using one hand over the upper jaw and the other lowering the jaw. Look clearly inside before reaching.",
                "Only if you can clearly see and firmly grasp the object, gently remove it with flat fingers or blunt tweezers without pushing it deeper.",
                "If the object cannot be seen or safely removed, perform modified gentle chest/abdominal thrusts only if trained: lift small pets' hind legs or wrap arms just behind the ribcage of large standing dogs and give up to 4–5 brief, firm inward-and-upward compressions.",
                "Recheck the mouth after thrusts and immediately transport to the nearest emergency veterinarian — even if the object comes out."
            ),
            safeActions = listOf(
                "Check visually inside the mouth in good light before touching anything",
                "Use gentle, steady reassurance and keep the pet's neck neutral",
                "Have a second person call the emergency vet while you prepare transport",
                "Arrange veterinary exam afterward to rule out throat swelling or internal injury"
            ),
            actionsToAvoid = listOf(
                "NEVER blindly sweep or force fingers deep down the throat (risks lodging the object further)",
                "NEVER use sharp instruments like scissors or pointed forceps inside the mouth",
                "NEVER give water or food until a veterinarian confirms the airway is clear",
                "NEVER delay veterinary care because the choking episode stopped briefly"
            ),
            whenToCallVet = listOf(
                "Immediately — every choking event is an emergency",
                "If your pet has labored breathing, noisy breaths, or pale/blue gums",
                "If the object cannot be safely removed within seconds",
                "Even after successful removal, to check for airway trauma or fluid in lungs"
            ),
            reviewedNote = "Veterinarian-reviewed guidance based on AAHA & AVMA emergency airway standards. Always seek professional veterinary evaluation."
        ),
        FirstAidGuideEntity(
            id = "snake_bites",
            title = "Snake Bites",
            shortSummary = "Potential venomous bite requiring rapid, calm veterinary care.",
            urgencyLevel = "CRITICAL",
            drawableName = "illus_snake_bite",
            sortOrder = 2,
            warningSigns = listOf(
                "Rapid swelling, redness, or bruising around one or two puncture marks",
                "Sudden yelping, limping, or licking furiously at a paw, leg, or face",
                "Weakness, shaking, collapse, or loss of coordination",
                "Excessive drooling, vomiting, or rapid shallow breathing",
                "Pale gums, dilated pupils, or confusion"
            ),
            steps = listOf(
                "Immediately move your pet (and yourself) away from the area where the snake was seen to prevent another bite.",
                "Keep your pet as calm, quiet, and still as possible — excitement and running pump venom faster through the bloodstream.",
                "If safe to do so, take a photo of the snake from a generous distance only. NEVER try to catch, corner, or kill the snake.",
                "Remove collars, harnesses, or tight gear near the bite site before swelling begins.",
                "Keep the bitten limb at or slightly below heart level and carry your pet to the car instead of letting them walk.",
                "Call the nearest emergency veterinary clinic on the way so staff can prepare antivenom and stabilization immediately."
            ),
            safeActions = listOf(
                "Carry the pet to limit muscle movement and slow venom spread",
                "Note the exact time of the bite and any symptoms you observe",
                "Keep the pet warm and quiet during transport",
                "Gently wipe away surface saliva or dirt around the wound only if it does not delay leaving"
            ),
            actionsToAvoid = listOf(
                "NEVER cut the bite wound or try to suck out venom by mouth or pump",
                "NEVER apply a tourniquet or tight bandage (causes severe tissue death)",
                "NEVER apply ice or cold packs directly on the bite (worsens local tissue damage)",
                "NEVER give human painkillers (ibuprofen, acetaminophen, aspirin) or herbal remedies",
                "NEVER chase or try to handle the snake for identification"
            ),
            whenToCallVet = listOf(
                "Immediately — treat ALL snake bites as medical emergencies, even if swelling looks small",
                "Call ahead to confirm whether the clinic stocks antivenom or can refer you immediately",
                "Even if the bite is believed to be non-venomous, to prevent serious infection and shock"
            ),
            reviewedNote = "Veterinarian-reviewed guidance aligned with AVMA & veterinary emergency toxicology protocols. Rapid antivenom access saves lives."
        ),
        FirstAidGuideEntity(
            id = "heatstroke",
            title = "Heatstroke",
            shortSummary = "Dangerous overheating in hot cars, humidity, or heavy exercise.",
            urgencyLevel = "CRITICAL",
            drawableName = "illus_heatstroke",
            sortOrder = 3,
            warningSigns = listOf(
                "Heavy, frantic panting and thick, ropey drooling",
                "Bright red, dark purple, or very pale gums and tongue",
                "Staggering, dizziness, weakness, or sudden collapse",
                "Vomiting or diarrhea (sometimes with blood)",
                "Rapid heartbeat, glassed-over eyes, or seizures"
            ),
            steps = listOf(
                "Immediately move your pet out of the sun or hot space into shade or an air-conditioned area.",
                "Begin gradual evaporative cooling: wet the coat thoroughly with COOL (never ice-cold) running tap water, focusing on the neck, belly, armpits, groin, and paw pads.",
                "Direct a gentle fan or car air conditioning across the damp coat to speed evaporation.",
                "If using cool damp towels, swap them every 2 minutes so they do NOT heat up and trap warmth against the body.",
                "Offer small sips of cool water ONLY if the pet is alert, swallowing normally, and not vomiting.",
                "Stop active cooling once symptoms ease (or temperature approaches ~103°F / 39.4°C) to avoid dangerous chilling, and transport straight to a veterinarian."
            ),
            safeActions = listOf(
                "Move to shade or AC immediately before anything else",
                "Use cool (room-temperature) water plus moving air for safe cooling",
                "Transport inside an air-conditioned vehicle with windows slightly open only if cooler outside",
                "Call the vet ahead so emergency cooling and IV fluids are ready on arrival"
            ),
            actionsToAvoid = listOf(
                "NEVER use ice water or ice baths (constricts surface blood vessels and traps deadly heat inside)",
                "NEVER leave a warm, wet towel draped over the pet without rotating it frequently",
                "NEVER force water into the mouth of a drowsy, collapsing, or vomiting pet",
                "NEVER assume your pet is fine just because panting slows down — organ damage can develop hours later"
            ),
            whenToCallVet = listOf(
                "Immediately for any suspected heatstroke — internal organs can suffer delayed injury",
                "If your pet shows wobbliness, vomiting, dark red gums, or collapses",
                "Always have a veterinarian monitor core temperature, hydration, and clotting afterward"
            ),
            reviewedNote = "Veterinarian-reviewed cooling protocol based on AAHA emergency hyperthermia recommendations. Cool gradually — never ice-shock."
        ),
        FirstAidGuideEntity(
            id = "poisoning",
            title = "Poisoning",
            shortSummary = "Ingestion or skin contact with toxic foods, plants, or chemicals.",
            urgencyLevel = "CRITICAL",
            drawableName = "illus_poisoning",
            sortOrder = 4,
            warningSigns = listOf(
                "Sudden vomiting, diarrhea, or unusual drooling/foaming",
                "Tremors, muscle twitching, staggering, or seizures",
                "Extreme lethargy, agitation, or sudden abnormal behavior",
                "Chemical odor on breath or fur, burns around the mouth or lips",
                "Chewed packaging, spilled medications, chocolate, grapes, lilies, xylitol, or cleaners"
            ),
            steps = listOf(
                "Immediately remove your pet from the toxic substance and keep other pets and children safely away.",
                "Check breathing, alertness, and heart rate. If unconscious, seizing, or having trouble breathing, go straight to the nearest emergency vet NOW.",
                "Collect the container, wrapper, plant sample, or pill bottle (and note how much may have been eaten and what time).",
                "Call your veterinarian or animal poison control hotline immediately BEFORE attempting any treatment at home.",
                "If toxin is on the fur or paws (paint, motor oil, cleaners), prevent licking and rinse gently with lukewarm water and mild dish soap only if advised by a vet.",
                "Transport your pet along with the product label or a sample of vomit in a sealed bag for fast veterinary diagnosis."
            ),
            safeActions = listOf(
                "Save exact product labels, ingredient lists, and estimated amount ingested",
                "Estimate your pet's approximate weight so the vet can calculate toxic doses quickly",
                "Prevent the pet from grooming contaminated fur with a clean towel barrier or cone",
                "Follow veterinary or poison control instructions word for word"
            ),
            actionsToAvoid = listOf(
                "NEVER induce vomiting unless a veterinarian or poison control explicitly tells you to (caustics, oils, and sharp items burn or rupture on the way back up)",
                "NEVER give milk, salt water, vegetable oil, burnt toast, or activated charcoal without veterinary dosing",
                "NEVER wait for symptoms to appear — many toxins (like xylitol, lilies in cats, and antifreeze) act silently before fatal organ failure",
                "NEVER give human medications to counteract a toxin"
            ),
            whenToCallVet = listOf(
                "Immediately upon discovering any suspected ingestion or chemical exposure",
                "Urgently for cats exposed to lilies (even pollen on fur can cause fatal kidney failure)",
                "Immediately for dogs ingesting chocolate, grapes/raisins, xylitol, onions, rodent bait, or human meds"
            ),
            reviewedNote = "Veterinarian-reviewed toxicology guidance aligned with ASPCA Animal Poison Control & AAHA guidelines."
        ),
        FirstAidGuideEntity(
            id = "wounds",
            title = "Wounds",
            shortSummary = "Cuts, paw lacerations, punctures, animal bites, and bleeding.",
            urgencyLevel = "URGENT",
            drawableName = "illus_wounds",
            sortOrder = 5,
            warningSigns = listOf(
                "Active bleeding that sprays, pulses, or does not stop within 5 minutes",
                "Deep, gaping, or jagged cuts exposing muscle, tendon, or bone",
                "Puncture wounds from bites, nails, sticks, or glass (high infection risk)",
                "Embedded objects still inside the wound",
                "Pale gums, rapid breathing, swelling, heat, or extreme pain"
            ),
            steps = listOf(
                "Calmly restrain your pet safely — painful injuries can cause instinctive snapping even in gentle dogs and cats.",
                "Put on clean disposable gloves if available. Leave deeply embedded objects IN PLACE so you do not cause sudden heavy bleeding.",
                "For active bleeding, place a clean sterile gauze pad or lint-free cloth firmly over the wound and apply steady direct pressure for 5–10 full minutes without peeking.",
                "If blood soaks through the first pad, do NOT pull it off — place fresh gauze directly on top and continue steady pressure.",
                "Once bleeding slows, protect the area lightly with a non-stick pad and self-adhering wrap snug enough to stay on, but loose enough to slip two fingers easily underneath.",
                "For minor surface scrapes only, gently flush with plain sterile saline or clean lukewarm running water before heading to a vet if needed."
            ),
            safeActions = listOf(
                "Apply steady direct pressure with sterile gauze or clean cloth",
                "Layer new gauze on top of blood-soaked gauze rather than ripping away clots",
                "Use plain sterile saline or clean lukewarm water to rinse minor dirt",
                "Check toes/paws below any bandage for coldness, swelling, or discomfort"
            ),
            actionsToAvoid = listOf(
                "NEVER pour hydrogen peroxide, rubbing alcohol, or undiluted bleach on wounds (destroys healthy healing cells)",
                "NEVER pull out deeply impaled sticks, glass, or metal objects — stabilize around them instead",
                "NEVER apply unprescribed human antibiotic creams, powders, or painkillers without vet advice",
                "NEVER wrap elastic bandages tightly or leave them on longer than 24 hours without vet recheck",
                "NEVER let your pet lick open wounds (mouth bacteria cause rapid infection)"
            ),
            whenToCallVet = listOf(
                "Immediately for heavy/pulsing bleeding, deep cuts, chest/abdominal wounds, or impaled objects",
                "Within hours for ANY animal bite or puncture wound (deep bacteria trap under skin quickly)",
                "If the wound looks dirty, swollen, warm, foul-smelling, or is on the face, eyes, or paws",
                "If your pet shows signs of shock (pale gums, cold paws, weakness, rapid breathing)"
            ),
            reviewedNote = "Veterinarian-reviewed wound management guidance based on AAHA & Red Cross Pet First Aid protocols."
        )
    )

    val checklistItems: List<ChecklistItemEntity> = listOf(
        // First-Aid Kit Items
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Sterile gauze pads & rolled gauze", description = "For controlling bleeding and protecting wounds cleanly.", sortOrder = 1),
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Non-stick wound dressings", description = "Prevents bandages from tearing open healing tissue.", sortOrder = 2),
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Self-adhering pet wrap (Vetrap)", description = "Secures gauze snugly without sticking to fur.", sortOrder = 3),
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Plain sterile saline solution", description = "For gently flushing dirt from eyes and minor scrapes.", sortOrder = 4),
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Blunt-tipped bandage scissors", description = "Safely trims wrap and fur around wounds.", sortOrder = 5),
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Digital rectal thermometer + lubricant", description = "Check core temperature safely during suspected heatstroke.", sortOrder = 6),
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Disposable nitrile gloves", description = "Protects both you and your pet when treating wounds.", sortOrder = 7),
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Soft muzzle or cloth strip", description = "Prevents accidental bites when a hurt pet is in pain (never muzzle a choking or vomiting pet).", sortOrder = 8),
        ChecklistItemEntity(category = CATEGORY_FIRST_AID_KIT, title = "Clean towels & emergency thermal blanket", description = "Useful for safe transport, cooling rotation, or shock warmth.", sortOrder = 9),

        // Emergency Vet Contacts
        ChecklistItemEntity(category = CATEGORY_VET_CONTACTS, title = "Primary daytime vet saved offline", description = "Add clinic name, address, and direct phone number in Nearby Vet.", sortOrder = 10),
        ChecklistItemEntity(category = CATEGORY_VET_CONTACTS, title = "24-hour emergency animal hospital saved", description = "Know the fastest open ER clinic for nights and weekends.", sortOrder = 11),
        ChecklistItemEntity(category = CATEGORY_VET_CONTACTS, title = "Local animal poison control number saved", description = "Keep hotline ready before attempting any toxin care.", sortOrder = 12),
        ChecklistItemEntity(category = CATEGORY_VET_CONTACTS, title = "Trusted backup caregiver phone saved", description = "Someone who can help drive or care for your pet in a crisis.", sortOrder = 13),

        // Pet Medical Info
        ChecklistItemEntity(category = CATEGORY_PET_MEDICAL, title = "Pet profile saved with breed & age", description = "Add every dog or cat in the Pet Profile tab.", sortOrder = 14),
        ChecklistItemEntity(category = CATEGORY_PET_MEDICAL, title = "Allergies & sensitivities recorded", description = "Helps emergency vets avoid dangerous medication reactions.", sortOrder = 15),
        ChecklistItemEntity(category = CATEGORY_PET_MEDICAL, title = "Current medications & doses noted", description = "Include heart, seizure, thyroid, or chronic condition meds.", sortOrder = 16),
        ChecklistItemEntity(category = CATEGORY_PET_MEDICAL, title = "Recent vaccination & microchip ID stored", description = "Add microchip number inside emergency medical notes.", sortOrder = 17),

        // Preparation Tasks
        ChecklistItemEntity(category = CATEGORY_PREPARATION, title = "Test calling your saved primary vet number", description = "Verify the dialer confirmation flow and phone number accuracy.", sortOrder = 18),
        ChecklistItemEntity(category = CATEGORY_PREPARATION, title = "Know the safest carrier or car restraint", description = "Keep a sturdy carrier or harness ready for quick departure.", sortOrder = 19),
        ChecklistItemEntity(category = CATEGORY_PREPARATION, title = "Store pet kit in an easy-to-grab spot", description = "Make sure every family member knows where the kit lives.", sortOrder = 20),
        ChecklistItemEntity(category = CATEGORY_PREPARATION, title = "Review all 5 offline emergency guides once", description = "Familiarize yourself with Choking, Snake Bites, Heatstroke, Poisoning, and Wounds before an emergency.", sortOrder = 21)
    )
}
