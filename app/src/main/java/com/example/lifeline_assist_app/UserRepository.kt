package com.example.lifeline_assist_app

import kotlinx.coroutines.flow.Flow

class UserRepository(private val dao: UserDao) {
    suspend fun registerUser(user: UserEntity): Long = dao.insertUser(user)

    suspend fun getUserByEmail(email: String): UserEntity? = dao.getUserByEmail(email)

    fun getUserById(id: Int): Flow<UserEntity?> = dao.getUserById(id)

    suspend fun getFirstUser(): UserEntity? = dao.getFirstUser()

    suspend fun updateUser(user: UserEntity) = dao.updateUser(user)
}

class EmergencyContactRepository(private val dao: EmergencyContactDao) {

    fun getContacts(userId: Int): Flow<List<EmergencyContactEntity>> =
        dao.getContactsByUser(userId)

    suspend fun getContactsOnce(userId: Int): List<EmergencyContactEntity> =
        dao.getContactsByUserOnce(userId)

    suspend fun addContact(contact: EmergencyContactEntity): Long =
        dao.insertContact(contact)

    suspend fun updateContact(contact: EmergencyContactEntity) =
        dao.updateContact(contact)

    suspend fun deleteContact(contact: EmergencyContactEntity) =
        dao.deleteContact(contact)

    fun getContactCount(userId: Int): Flow<Int> = dao.getContactCount(userId)
}

class SosLogRepository(private val dao: SosLogDao) {

    suspend fun logSos(log: SosLogEntity): Long = dao.insertLog(log)

    suspend fun updateLog(log: SosLogEntity) = dao.updateLog(log)

    fun getLogsForUser(userId: Int): Flow<List<SosLogEntity>> =
        dao.getLogsByUser(userId)

    fun getRecentLogs(): Flow<List<SosLogEntity>> = dao.getRecentLogs()
}

class FirstAidRepository(private val dao: FirstAidGuideDao) {

    fun getAllGuides(): Flow<List<FirstAidGuideEntity>> = dao.getAllGuides()

    fun getGuidesByCategory(category: String): Flow<List<FirstAidGuideEntity>> =
        dao.getGuidesByCategory(category)

    suspend fun getGuideById(id: Int): FirstAidGuideEntity? = dao.getGuideById(id)

    fun searchGuides(query: String): Flow<List<FirstAidGuideEntity>> =
        dao.searchGuides(query)

    fun getCategories(): Flow<List<String>> = dao.getCategories()

    suspend fun seedIfEmpty() {
        if (dao.getCount() == 0) dao.insertAll(FirstAidSeeder.guides)
    }
}

class NearbyLocationRepository(private val dao: NearbyLocationDao) {

    fun getAllLocations(): Flow<List<NearbyLocationEntity>> = dao.getAllLocations()

    fun getByType(type: String): Flow<List<NearbyLocationEntity>> =
        dao.getLocationsByType(type)

    suspend fun refreshLocations(locations: List<NearbyLocationEntity>) {
        dao.clearAll()
        dao.insertAll(locations)
    }
}

object FirstAidSeeder {
    val guides = listOf(

        // CARDIAC
        FirstAidGuideEntity(
            category = "Cardiac",
            title = "Cardiac Arrest (CPR)",
            severity = "HIGH",
            iconName = "favorite",
            symptoms = "unresponsive|not breathing normally|no pulse|collapsed suddenly",
            steps = """[
                "Call emergency services (911 or local number) immediately.",
                "Lay the person flat on their back on a firm surface.",
                "Kneel beside them and place the heel of your hand on the center of their chest.",
                "Place your other hand on top and interlace your fingers.",
                "Push down hard and fast — at least 2 inches deep at 100–120 compressions per minute.",
                "After 30 compressions, tilt their head back, lift the chin, and give 2 rescue breaths.",
                "Continue 30 compressions : 2 breaths until help arrives or they recover.",
                "If an AED is available, use it as soon as possible."
            ]"""
        ),
        FirstAidGuideEntity(
            category = "Cardiac",
            title = "Heart Attack",
            severity = "HIGH",
            iconName = "favorite_border",
            symptoms = "chest pain or pressure|pain spreading to arm or jaw|shortness of breath|sweating|nausea",
            steps = """[
                "Call emergency services immediately — do not drive yourself.",
                "Have the person sit or lie down in a comfortable position.",
                "Loosen any tight clothing around the neck and chest.",
                "If the person is conscious and not allergic, give one aspirin (325 mg) to chew.",
                "Monitor breathing and pulse. Be ready to start CPR if they become unresponsive.",
                "Stay calm and reassure the person until help arrives."
            ]"""
        ),

        // CHOKING
        FirstAidGuideEntity(
            category = "Choking",
            title = "Choking — Adult or Child",
            severity = "HIGH",
            iconName = "air",
            symptoms = "unable to speak or cry|clutching throat|turning blue|weak cough|cannot breathe",
            steps = """[
                "Ask loudly: 'Are you choking?' — if they cannot speak, act immediately.",
                "Stand behind the person and wrap your arms around their waist.",
                "Make a fist with one hand and place it just above the navel, below the breastbone.",
                "Grasp your fist with the other hand and give sharp upward thrusts (Heimlich maneuver).",
                "Repeat thrusts until the object is expelled or the person loses consciousness.",
                "If unconscious, lower them to the floor and start CPR. Each time you open the airway, look for the object before giving breaths."
            ]"""
        ),
        FirstAidGuideEntity(
            category = "Choking",
            title = "Choking — Infant (Under 1 Year)",
            severity = "HIGH",
            iconName = "child_care",
            symptoms = "cannot cry or make noise|weak cry|blue lips|cannot breathe",
            steps = """[
                "Hold the infant face-down on your forearm, supporting the head.",
                "Give 5 firm back blows between the shoulder blades with the heel of your hand.",
                "Flip infant face-up. Give 5 chest thrusts using 2 fingers on center of chest.",
                "Repeat back blows and chest thrusts until object is dislodged.",
                "If infant becomes unresponsive, begin infant CPR and call emergency services.",
                "Never perform abdominal thrusts on an infant."
            ]"""
        ),

        //  BLEEDING
        FirstAidGuideEntity(
            category = "Bleeding",
            title = "Severe External Bleeding",
            severity = "HIGH",
            iconName = "bloodtype",
            symptoms = "heavy bleeding|blood soaking through bandages|deep wound|signs of shock",
            steps = """[
                "Call emergency services for major wounds.",
                "Put on gloves or use a clean cloth to protect yourself.",
                "Apply firm, direct pressure to the wound with a clean cloth or bandage.",
                "Do NOT remove the cloth — if it soaks through, add more on top.",
                "If the wound is on a limb and bleeding is life-threatening, apply a tourniquet 2–3 inches above the wound.",
                "Note the time the tourniquet was applied.",
                "Keep the person still and warm. Monitor for shock (pale, cold, rapid breathing).",
                "Maintain pressure until emergency services arrive."
            ]"""
        ),
        FirstAidGuideEntity(
            category = "Bleeding",
            title = "Nosebleed",
            severity = "LOW",
            iconName = "water_drop",
            symptoms = "blood from nostril|blood dripping down throat",
            steps = """[
                "Have the person sit upright and lean slightly forward (not backward).",
                "Pinch the soft part of the nose firmly just below the bony bridge.",
                "Hold for 10–15 minutes without releasing.",
                "Breathe through the mouth during this time.",
                "Apply a cold compress to the bridge of the nose.",
                "Seek medical help if bleeding does not stop after 20 minutes or follows a head injury."
            ]"""
        ),

        //  BURNS
        FirstAidGuideEntity(
            category = "Burns",
            title = "Minor Burns (1st Degree)",
            severity = "LOW",
            iconName = "local_fire_department",
            symptoms = "red skin|pain|minor swelling|no blisters",
            steps = """[
                "Cool the burn immediately with cool (not ice cold) running water for 10–20 minutes.",
                "Do NOT use ice, butter, or toothpaste.",
                "Cover loosely with a sterile non-stick bandage or clean cloth.",
                "Take over-the-counter pain relief (e.g., ibuprofen or paracetamol) if needed.",
                "Do NOT break any blisters if they form.",
                "Seek medical advice if the burn is larger than 3 inches or on the face, hands, or joints."
            ]"""
        ),
        FirstAidGuideEntity(
            category = "Burns",
            title = "Severe Burns (2nd/3rd Degree)",
            severity = "HIGH",
            iconName = "whatshot",
            symptoms = "blistering|white or charred skin|no pain in area|large burn area|smoke inhalation",
            steps = """[
                "Call emergency services immediately.",
                "Do NOT remove burned clothing stuck to the skin.",
                "Cool the burn with cool running water for 20 minutes if possible.",
                "Do NOT use ice, creams, or home remedies.",
                "Cover loosely with a clean, damp cloth — do not wrap tightly.",
                "Keep the person warm to prevent shock.",
                "Do NOT give food or water if burn is severe.",
                "Monitor breathing — be ready to start CPR if needed."
            ]"""
        ),

        // SEIZURE
        FirstAidGuideEntity(
            category = "Seizure",
            title = "Epileptic Seizure",
            severity = "HIGH",
            iconName = "psychology",
            symptoms = "convulsions|loss of consciousness|uncontrolled jerking|stiff muscles|confusion after",
            steps = """[
                "Stay calm. Note the time when the seizure starts.",
                "Clear the area of hard or sharp objects.",
                "Cushion the person's head with something soft.",
                "Turn them gently onto their side to prevent choking.",
                "Do NOT hold them down or put anything in their mouth.",
                "Do NOT give water or food until they are fully conscious.",
                "Stay with them until they recover and are fully alert.",
                "Call emergency services if: seizure lasts more than 5 minutes, they don't regain consciousness, or it's their first seizure."
            ]"""
        ),

        //  FRACTURES
        FirstAidGuideEntity(
            category = "Fractures",
            title = "Suspected Fracture / Broken Bone",
            severity = "MEDIUM",
            iconName = "accessibility",
            symptoms = "severe pain at injury site|swelling or bruising|deformity|inability to move limb|bone visible",
            steps = """[
                "Call emergency services if the fracture is severe or involves the spine, pelvis, or skull.",
                "Do NOT attempt to straighten or realign the bone.",
                "Immobilize the injured area in the position found.",
                "Apply a splint using rigid material (board, stick) padded with soft material.",
                "Tie the splint above and below the fracture — not over it.",
                "For open fractures (bone visible), cover with clean cloth. Do not push the bone back.",
                "Apply ice wrapped in cloth to reduce swelling.",
                "Monitor circulation below the fracture (check pulse, sensation, and color)."
            ]"""
        ),

        // POISONING
        FirstAidGuideEntity(
            category = "Poisoning",
            title = "Suspected Poisoning",
            severity = "HIGH",
            iconName = "warning",
            symptoms = "nausea or vomiting|confusion|difficulty breathing|burns around mouth|unknown substance ingested",
            steps = """[
                "Call emergency services or Poison Control immediately.",
                "Do NOT induce vomiting unless directed by medical personnel.",
                "If the person is unconscious, place in recovery position (on their side).",
                "If poison is on skin, remove contaminated clothing and rinse skin with water for 15–20 minutes.",
                "If poison is in eyes, flush with clean water for 15–20 minutes.",
                "Bring the substance container or note its name to give to responders.",
                "Monitor breathing and be ready to start CPR if needed."
            ]"""
        ),

        // STROKE
        FirstAidGuideEntity(
            category = "Stroke",
            title = "Stroke — FAST Response",
            severity = "HIGH",
            iconName = "psychology_alt",
            symptoms = "face drooping|arm weakness|speech difficulty|sudden confusion|severe headache|vision problems",
            steps = """[
                "Use the FAST test: Face drooping, Arm weakness, Speech difficulty, Time to call.",
                "Call emergency services immediately — time is critical for stroke treatment.",
                "Note the exact time symptoms started.",
                "Keep the person calm and still.",
                "Do NOT give food, water, or medication.",
                "If unconscious and not breathing normally, begin CPR.",
                "Loosen restrictive clothing.",
                "Reassure the person and stay with them until help arrives."
            ]"""
        ),

        //  DROWNING
        FirstAidGuideEntity(
            category = "Drowning",
            title = "Near-Drowning",
            severity = "HIGH",
            iconName = "pool",
            symptoms = "unconscious after water submersion|coughing|not breathing|blue lips",
            steps = """[
                "Ensure your own safety before entering water.",
                "Call emergency services immediately.",
                "Remove the person from water carefully.",
                "Check for responsiveness and normal breathing.",
                "If not breathing, start CPR immediately: 5 rescue breaths, then 30 compressions.",
                "Continue CPR until help arrives or the person recovers.",
                "Even if the person seems fine, they must be evaluated medically — secondary drowning is a risk.",
                "Keep the person warm to prevent hypothermia."
            ]"""
        ),

        // ALLERGIC REACTION
        FirstAidGuideEntity(
            category = "Allergic Reaction",
            title = "Anaphylaxis (Severe Allergy)",
            severity = "HIGH",
            iconName = "coronavirus",
            symptoms = "throat swelling|difficulty breathing|hives|drop in blood pressure|dizziness|rapid pulse",
            steps = """[
                "Call emergency services immediately.",
                "If the person has an epinephrine auto-injector (EpiPen), help them use it in the outer thigh.",
                "Have the person lie down with legs elevated (unless breathing is difficult — then sit up).",
                "A second EpiPen dose can be given after 5–15 minutes if symptoms do not improve.",
                "If breathing stops, begin CPR.",
                "Do NOT give antihistamines as a substitute for epinephrine in anaphylaxis.",
                "Stay with the person — symptoms can return after initial improvement."
            ]"""
        )
    )
}



