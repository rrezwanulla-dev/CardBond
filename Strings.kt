package com.cardbond.app

enum class Lang { BN, EN }

class S(private val lang: Lang) {
    private fun t(bn: String, en: String) = if (lang == Lang.BN) bn else en

    val yourName = t("আপনার নাম", "Your name")
    val createRoom = t("রুম তৈরি করুন (Host)", "Create room (Host)")
    val joinRoom = t("রুমে যোগ দিন", "Join room")
    val hostIpLabel = t("Host-এর IP (যেমন 192.168.43.1)", "Host IP (e.g. 192.168.43.1)")
    val hostHint = t(
        "প্রথমে ফোনে Hotspot চালু করুন, তারপর রুম তৈরি করুন। বাকিরা সেই Hotspot-এ যুক্ত হয়ে নিচে Host-এর IP দেবে।",
        "Turn on your phone's Hotspot first, then create the room. Others connect to it and enter the Host IP."
    )
    val connecting = t("সংযোগ হচ্ছে…", "Connecting…")
    val cancel = t("বাতিল", "Cancel")
    val needName = t("আগে নাম লিখুন", "Enter your name first")

    val lobby = t("অপেক্ষাকক্ষ", "Lobby")
    val yourIp = t("আপনার IP (অন্যদের বলুন)", "Your IP (tell the others)")
    val players = t("খেলোয়াড়", "Players")
    val matchingCount = t("মিলাতে কার্ড (Matching Count)", "Cards to match (Matching Count)")
    val cardNamesLabel = t("কার্ডের নাম (কমা দিয়ে আলাদা করুন)", "Card names (comma separated)")
    fun namesNeeded(have: Int, need: Int) =
        t("কার্ডের নাম $have টি, খেলোয়াড় $need জন। দুটি সমান হতে হবে।",
            "$have card names, $need players. They must be equal.")
    val start = t("খেলা শুরু করুন", "Start game")
    val waitHost = t("Host খেলা শুরু করার জন্য অপেক্ষা করুন…", "Waiting for the Host to start…")
    val disconnected = t("সংযোগ বিচ্ছিন্ন", "Disconnected")

    val table = t("টেবিলের সিরিয়াল", "Seating order")
    fun cards(n: Int) = t("$n টি কার্ড", "$n cards")
    val yourTurn = t("আপনার পালা: একটি কার্ড বেছে পাস করুন", "Your turn: pick a card and pass it")
    fun turnOf(name: String) = t("$name-এর পালা", "$name's turn")
    val yourCards = t("আপনার কার্ড", "Your cards")
    val pass = t("পরের জনকে দিন", "Pass to next")
    val declare = t("Declare", "Declare")
    fun finished(pos: Int) = t("শেষ: $pos নম্বর", "Done: #$pos")
    fun declaredBanner(name: String, pos: Int) =
        t("$name Declare করেছে। পজিশন $pos", "$name declared. Position $pos")
    fun receivedTitle(from: String) = t("$from থেকে কার্ড এসেছে", "Card received from $from")
    val ok = t("ঠিক আছে", "OK")

    val gameOver = t("খেলা শেষ", "Game over")
    fun position(p: Int) = t("$p নম্বর", "#$p")
    val backHome = t("হোমে ফিরুন", "Back to home")

    fun notice(code: String, fallback: String) = when (code) {
        "NOT_YOUR_TURN" -> t("এখন আপনার পালা নয়", "Not your turn")
        "CARD_NOT_IN_HAND" -> t("এই কার্ড আপনার হাতে নেই", "That card is not in your hand")
        "INVALID_DECLARE" -> t("এখনো সব কার্ড মেলেনি", "Your cards don't all match yet")
        "ALREADY_FINISHED" -> t("আপনি ইতিমধ্যে শেষ করেছেন", "You already finished")
        "GAME_OVER" -> t("খেলা শেষ", "Game over")
        "GAME_STARTED" -> t("খেলা শুরু হয়ে গেছে", "The game already started")
        else -> fallback
    }
}
