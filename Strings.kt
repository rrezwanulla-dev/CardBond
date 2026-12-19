package com.cardbond.app

enum class Lang { BN, EN }

class S(private val lang: Lang) {
    private fun t(bn: String, en: String) = if (lang == Lang.BN) bn else en

    // home
    val tagline = "Play • Match • Win"
    val yourName = t("আপনার নাম", "Your name")
    val needName = t("আগে নাম লিখুন", "Enter your name first")
    val createRoom = t("রুম তৈরি করুন", "Create Room")
    val createRoomSub = t("নতুন খেলা শুরু করুন", "Start a new game")
    val joinRoom = t("রুমে যোগ দিন", "Join Room")
    val joinRoomSub = t("কোনো রুমে যুক্ত হোন", "Connect to a room")
    val howToPlay = t("কীভাবে খেলতে হয়", "How to Play")
    val howToPlaySub = t("নিয়মগুলো জানুন", "Learn the rules")

    val navHome = t("হোম", "HOME")
    val navRules = t("নিয়ম", "RULES")
    val navLang = t("ভাষা", "LANGUAGE")
    val bannerText = t("২০ জন পর্যন্ত • Hotspot-এ অফলাইন খেলা", "Up to 20 players • Offline over hotspot")
    val clockwise = t("ঘড়ির কাঁটার দিকে কার্ড ঘুরবে", "Cards pass clockwise")

    val navSettings = t("সেটিংস", "SETTINGS")
    val welcomeTitle = t("স্বাগতম!", "Welcome!")
    val welcomeSub = t("আপনার নাম লিখুন। এটি একবারই লাগবে, পরে সেটিংসে বদলানো যাবে।", "Enter your name. You only do this once, and can change it later in Settings.")
    val continueBtn = t("এগিয়ে যান", "Continue")
    val settings = t("সেটিংস", "Settings")
    val profile = t("প্রোফাইল", "Profile")
    val edit = t("এডিট", "Edit")
    val save = t("সংরক্ষণ", "Save")
    val editNameTitle = t("নাম পরিবর্তন", "Change name")
    val themeTitle = t("থিম", "Theme")
    val darkMode = t("ডার্ক", "Dark")
    val lightMode = t("লাইট", "Light")
    val languageTitle = t("ভাষা", "Language")

    // create room
    val createTitle = t("রুম তৈরি", "Create Room")
    val gameSettings = t("খেলার সেটিংস", "Game Settings")
    val matchingCountLabel = t("কয়টি কার্ড মেলাতে হবে (Matching Count)", "Cards to match (Matching Count)")
    val cardNamesLabel = t("কার্ডের নাম (নিজের মতো)", "Card Names (custom)")
    val addCard = t("কার্ড যোগ", "Add Card")
    fun eachCardInfo(n: Int) = t("প্রতিটি কার্ডের নামে $n টি করে কার্ড থাকবে।", "Each card name will have $n cards.")
    val namesInfo = t(
        "খেলোয়াড়ের সমান সংখ্যক নাম লাগে। কম থাকলে নিজে থেকে যোগ হবে, বেশি থাকলে বাড়তিগুলো বাদ যাবে।",
        "One name per player is used. Missing names are added automatically, extra ones are ignored."
    )
    val startServer = t("লোকাল সার্ভার চালু করুন", "Start Local Server")
    val hotspotFirst = t("আগে ফোনের Hotspot চালু করুন", "Turn on your phone's Hotspot first")
    val starting = t("চালু হচ্ছে…", "Starting…")
    val newCardTitle = t("নতুন কার্ডের নাম", "New card name")
    val add = t("যোগ করুন", "Add")
    val cancel = t("বাতিল", "Cancel")

    // join room
    val joinTitle = t("রুমে যোগ দিন", "Join Room")
    val connectToHost = t("Host-এর সাথে যুক্ত হোন", "Connect to Host")
    val connectHint = t("Host-এর Hotspot-এ যুক্ত থাকুন, রুম নিজে থেকেই নিচে দেখা যাবে।", "Stay connected to the Host's hotspot. Rooms appear below by themselves.")
    val availableRooms = t("পাওয়া রুম", "Available Rooms")
    val searching = t("রুম খোঁজা হচ্ছে…", "Searching for rooms…")
    fun roomOf(host: String) = t("$host-এর রুম", "$host's Room")
    val roomRunning = t("খেলা চলছে", "In game")
    val manualIp = t("নিজে IP দিয়ে যুক্ত হোন", "Connect with IP manually")
    val hostIpLabel = t("Host-এর IP", "Host IP")
    val connect = t("যুক্ত হোন", "Connect")
    val connecting = t("সংযোগ হচ্ছে…", "Connecting…")

    // lobby
    val lobbyTitle = t("লবি", "Game Lobby")
    val hostedBy = t("Host", "Hosted by")
    fun playersJoined(n: Int) = t("খেলোয়াড় যুক্ত: $n / 20", "Players joined: $n / 20")
    fun matchingInfo(n: Int) = t("মেলাতে হবে: $n টি কার্ড", "Matching count: $n")
    fun winnersInfo(k: Int) = t("প্রথম $k জন জিতবে", "First $k players win")
    val yourIp = t("আপনার IP", "Your IP")
    val startGame = t("খেলা শুরু করুন", "Start Game")
    val needTwo = t("কমপক্ষে ২ জন লাগবে", "At least 2 players needed")
    val waitHost = t("Host খেলা শুরু করার অপেক্ষা…", "Waiting for the Host to start…")
    val leaveRoom = t("রুম ছাড়ুন", "Leave room")
    val disconnectedRetry = t("সংযোগ নেই, আবার চেষ্টা চলছে…", "Disconnected, retrying…")

    // game
    fun turnOf(name: String) = t("$name-এর পালা", "$name's turn")
    val yourTurn = t("আপনার পালা", "Your turn")
    val pickCard = t("একটি কার্ড বেছে পাঠান", "Select a card to send")
    val sendCard = t("কার্ড পাঠান", "Send Card")
    val declare = t("Declare", "Declare")
    val yourCards = t("আপনার কার্ড", "Your cards")
    val lockedHint = t("এইমাত্র পাওয়া কার্ড এখন দেওয়া যাবে না, পরের বার দেবেন", "You can't pass the card you just received. Next round.")
    fun youWon(pos: Int) = t("অভিনন্দন! আপনি $pos নম্বরে জিতেছেন", "You won! Position #$pos")
    fun declaredBanner(name: String, pos: Int) = t("$name Declare করেছে (পজিশন $pos)", "$name declared (position $pos)")
    fun receivedTitle(from: String) = t("$from থেকে কার্ড এসেছে!", "Card received from $from!")
    fun haveMatching(n: Int) = t("আপনার হাতে এখন $n টি মেলানো কার্ড!", "You now have $n matching cards!")
    val ok = t("ঠিক আছে", "OK")
    fun winnersLeft(k: Int) = t("প্রথম $k জন জিতবে", "First $k win")

    // results
    val congrats = t("অভিনন্দন!", "Congratulations!")
    val winnersTitle = t("বিজয়ী", "Winners")
    val losersTitle = t("এবার হারলেন", "Better luck next time")
    val playAgain = t("আবার খেলুন", "Play Again")
    val waitHostAgain = t("Host আবার শুরু করার অপেক্ষা…", "Waiting for the Host…")
    val backHome = t("হোমে ফিরুন", "Home")

    // how to play
    val howTitle = t("কীভাবে খেলতে হয়", "How to Play")
    val rules = listOf(
        t("সবাই নিজের ফোনে খেলে। একজন Host Hotspot চালু করে, বাকিরা সেখানে যুক্ত হয়।", "Everyone plays on their own phone. One Host turns on the hotspot, the others connect."),
        t("সবার হাতে সমান কার্ড থাকে। যার কাছে ✖ কার্ড পড়ে, তার হাতে একটি বেশি থাকে এবং সে-ই প্রথম চাল দেয়।", "Everyone gets the same number of cards. Whoever gets the ✖ card holds one extra and plays first."),
        t("নিজের পালায় একটি কার্ড বেছে পরের জনকে পাঠান। সে কার্ডটি নিজের ফোনে খুলে দেখে।", "On your turn pick one card and send it to the next player. Only they can see it."),
        t("এইমাত্র পাওয়া কার্ড সাথে সাথে দেওয়া যায় না, পরের বার ঘুরে এলে দেওয়া যাবে।", "A card you just received can't be passed right away, only next time around."),
        t("একই নামের নির্দিষ্ট সংখ্যক কার্ড জমলে Declare চাপুন।", "When you hold enough cards of the same name, press Declare."),
        t("প্রথম কয়েকজন Declare করলেই খেলা শেষ: ৪ জনে ২, ৬ জনে ৩, ৮ জনে ৪, ১০ জনে ৪ জন জেতে।", "The game ends once the first few have declared: 2 of 4, 3 of 6, 4 of 8, 4 of 10."),
        t("ভুল Declare করলে শাস্তি নেই, শুধু ✖ দেখাবে। সর্বোচ্চ ২০ জন খেলতে পারে।", "A wrong Declare has no penalty, you only see ✖. Up to 20 players can play.")
    )

    fun notice(code: String, fallback: String) = when (code) {
        "NOT_YOUR_TURN" -> t("এখন আপনার পালা নয়", "Not your turn")
        "CARD_NOT_IN_HAND" -> t("এই কার্ড আপনার হাতে নেই", "That card is not in your hand")
        "CARD_JUST_RECEIVED" -> t("এইমাত্র পাওয়া কার্ড এখন দেওয়া যাবে না", "You can't pass the card you just received yet")
        "INVALID_DECLARE" -> t("এখনো সব কার্ড মেলেনি", "Your cards don't all match yet")
        "ALREADY_FINISHED" -> t("আপনি ইতিমধ্যে শেষ করেছেন", "You already finished")
        "GAME_OVER" -> t("খেলা শেষ", "Game over")
        "GAME_STARTED" -> t("খেলা শুরু হয়ে গেছে", "The game already started")
        "ROOM_FULL" -> t("রুম ভর্তি", "The room is full")
        else -> fallback
    }
}
