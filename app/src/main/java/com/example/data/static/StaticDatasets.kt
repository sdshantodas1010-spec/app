package com.example.data.static

import com.example.data.model.AcademicCalendarEvent
import com.example.data.model.BusStopEta
import com.example.data.model.BusStopInfo
import com.example.data.model.BusTrip
import com.example.data.model.FacultyMember
import com.example.data.model.GalleryPhotoItem
import com.example.data.model.GebStudent

object StaticDatasets {
    val GEB_STUDENTS = listOf(
        GebStudent("202551211001", "ISRAT JAHAN RIMA"),
        GebStudent("202551211003", "MOHAMMAD MUNTASIR HOSSAIN"),
        GebStudent("202551211004", "AFIA ANJUM OISHI"),
        GebStudent("202551211005", "NASHRAH HUQ"),
        GebStudent("202551211006", "TAHIA TASNIM NUSAIBA"),
        GebStudent("202551211007", "AL-IMRAN"),
        GebStudent("202551211008", "MD. RAFID HASAN REZA"),
        GebStudent("202551211009", "SANJIDA YEASMIN"),
        GebStudent("202551211011", "SALSABIL TAJRIN RAKA"),
        GebStudent("202551211012", "SYEDA TANISHA TAHSIN"),
        GebStudent("202551211013", "SULTANUL ARIFIN"),
        GebStudent("202551211014", "SHAHANSHAH SHAHAB"),
        GebStudent("202551211015", "PRIONTY BARUA"),
        GebStudent("202551211016", "NAFIS IMAM SHARIAR"),
        GebStudent("202551211017", "MST. FATEMA TUZ ZOHRA"),
        GebStudent("202551211018", "FARIA JAHAN"),
        GebStudent("202551211020", "NOWREEN ANJUM"),
        GebStudent("202551211021", "NABIHA NAWWAR"),
        GebStudent("202551211022", "MUHAIMINUL ISLAM"),
        GebStudent("202551211023", "NAZIFA TAHSIN"),
        GebStudent("202551211024", "ASHRAFUZZAMAN CHOWDHURY"),
        GebStudent("202551211025", "TASNIA HAQUE"),
        GebStudent("202551211026", "SAMIA ISLAM"),
        GebStudent("202551211027", "NAZIA SULTANA ZITU"),
        GebStudent("202551211028", "AFIF AL MAHMUD"),
        GebStudent("202551211030", "NOWSIN CHOWDHURY"),
        GebStudent("202551211032", "FARJANA KHATUN"),
        GebStudent("202551211033", "SHAYON CHOWDHURY"),
        GebStudent("202551211034", "TAHIA BINTE TARIF"),
        GebStudent("202551211051", "SHANTO DAS"),
        GebStudent("202551211052", "SUBORNO DEB"),
        GebStudent("202551211053", "TANZINA CHOWDHURY")
    )

    val TEACHERS = listOf(
        FacultyMember("Dr Md Abul Kalam Azad", "Professor", "+8801715160921", "dakazad-btc@sust.edu"),
        FacultyMember("Md Shamsul Haque Prodhan, PhD", "Professor", "+8801745395995", "shamsulhp-btc@sust.edu"),
        FacultyMember("Dr S M Abu Sayem", "Professor", "+8801717082520", "asayem08@yahoo.com"),
        FacultyMember("Dr Md Kamrul Islam", "Professor", "+8801716439353", "kamrul-gen@sust.edu"),
        FacultyMember("Dr. Md. Abdullah Al Mamun", "Professor & Head", "+8801714516919", "mamamun-geb@sust.edu", isHead = true),
        FacultyMember("Dr. Md. Faruque Miah", "Professor", "+8801712865321", "faruque-btc@sust.edu"),
        FacultyMember("Dr Mohammad Jakir Hosen", "Professor", "+8801777195857", "jakir-gen@sust.edu"),
        FacultyMember("Dr. Md Jahangir Alam", "Professor", "+8801911939040", "jahangir-btc@sust.edu"),
        FacultyMember("Dr. Mohammad Zahangir Alam", "Professor", "+8801712121397", "mzalam-geb@sust.edu"),
        FacultyMember("Asif Iqbal, Ph.D.", "Professor", "+8801717552542", "asif-gen@sust.edu"),
        FacultyMember("Md Asraful Jahan, PhD", "Professor", "+8801911825536", "jahan-gen@sust.edu"),
        FacultyMember("Md Shakhinur Islam Mondal, PhD", "Professor", "+8801787964757", "shakhin200-gen@sust.edu"),
        FacultyMember("Dr. Md Ashrafuzzaman", "Professor", "+8801304189111", "azamangeb-gen@sust.edu"),
        FacultyMember("Anindita Chakraborty, PhD", "Professor", "+8801785767517", "anindita-geb@sust.edu"),
        FacultyMember("Dr. Gokul Chandra Biswas", "Professor", "+8801787114414", "gcbiswas-geb@sust.edu"),
        FacultyMember("Md Jahangir Alam, PhD", "Professor", "+8801919318542", "jahangir-geb@sust.edu"),
        FacultyMember("Zobada Kanak Khan", "Associate Professor", "+8801753882274", "zkkhangeb@yahoo.com"),
        FacultyMember("Dr. Md Javed FOYSAL", "Associate Professor", "+8801792508919", "mjfoysal-geb@sust.edu"),
        FacultyMember("Md Hazrat Ali", "Associate Professor", "+8801716299245", "hazratali-geb@sust.edu"),
        FacultyMember("Ziaul Faruque Joy", "Associate Professor", "+8801674951523", "zfjoy-geb@sust.edu"),
        FacultyMember("Md Toasin Hossain Aunkor", "Assistant Professor", "+8801628752727", "toasin-geb@sust.edu"),
        FacultyMember("Asif Mahmud", "Assistant Professor", "+8801723154515", "asif-geb@sust.edu"),
        FacultyMember("G. M. Nurnabi Azad Jewel", "Assistant Professor", "+8801712404214", "najewel-geb@sust.edu"),
        FacultyMember("Musammat Kulsuma Begum", "Lecturer", "01345779258", "mkulsuma-geb@sust.edu")
    )

    val OFFICERS = listOf(
        FacultyMember("Gulam Rumman Chowdhury", "Administrative Officer", "+8801710495475", "rumelahmed92@yhaoo.com")
    )

    val ADVISORS = listOf(
        FacultyMember("Asif Iqbal, Ph.D.", "Professor · Student Advisor", "+8801717552542", "asif-gen@sust.edu", counselingHours = "Every Sunday 02.00pm - 03.00 pm"),
        FacultyMember("Md Asraful Jahan, PhD", "Professor · Student Advisor", "+8801911825536", "jahan-gen@sust.edu", counselingHours = "Every Wednesday 12.00pm - 01.00 pm")
    )

    val BUS_STOPS = mapOf(
        "Campus" to BusStopInfo("Campus", "ক্যাম্পাস", "Campus", "প্রধান ফটক (১ কিলো) ও কেন্দ্রীয় গোলচত্বর বাস-বে"),
        "Modina Market" to BusStopInfo("Modina Market", "মদিনা মার্কেট", "Modina Market", "মদিনা মার্কেট পয়েন্ট ওভারব্রিজের পশ্চিম পাশ"),
        "Subidbazar" to BusStopInfo("Subidbazar", "সুবিদবাজার", "Subidbazar", "সুবিদবাজার পয়েন্ট ফুটওভার ব্রিজ সংলগ্ন মোড়"),
        "Ambarkhana" to BusStopInfo("Ambarkhana", "আম্বরখানা", "Ambarkhana", "আম্বরখানা পয়েন্ট গোলচত্বর সংলগ্ন"),
        "Lakkatura" to BusStopInfo("Lakkatura", "লাক্কাতুরা", "Lakkatura", "লাক্কাতুরা গলফ ক্লাব ও চা-বাগান গেইট"),
        "Eidgah" to BusStopInfo("Eidgah", "ঈদগাহ", "Eidgah", "শাহী ঈদগাহ ময়দান প্রধান ফটক সংলগ্ন"),
        "Baluchor" to BusStopInfo("Baluchor", "বালুচর", "Baluchor", "বালুচর পয়েন্ট ও টুলটিকর মসজিদ মোড়"),
        "Tilagor" to BusStopInfo("Tilagor", "টিলাগড়", "Tilagor", "টিলাগড় পয়েন্ট (এমসি কলেজ / তামাবিল রোড)"),
        "Shibgonj" to BusStopInfo("Shibgonj", "শিবগঞ্জ", "Shibgonj", "শিবগঞ্জ বাজার মেইন পয়েন্ট"),
        "Kumarpara" to BusStopInfo("Kumarpara", "কুমারপাড়া", "Kumarpara", "কুমারপাড়া পয়েন্ট ও কাজীটুলা সড়ক মুখ"),
        "Naiorpul" to BusStopInfo("Naiorpul", "নাইওরপুল", "Naiorpul", "নাইওরপুল পয়েন্ট (রামকৃষ্ণ মিশন মোড়)"),
        "Jail Road" to BusStopInfo("Jail Road", "জেল রোড", "Jail Road", "জেল রোড পয়েন্ট ও ওসমানী উদ্যান মুখ"),
        "Nayasarak Point" to BusStopInfo("Nayasarak Point", "নয়াসড়ক পয়েন্ট", "Nayasarak", "নয়াসড়ক চার্চ মোড় সংলগ্ন"),
        "Chouhatta" to BusStopInfo("Chouhatta", "চৌহাট্টা", "Chouhatta", "চৌহাট্টা পয়েন্ট / আলিয়া মাদ্রাসা মাঠ সংলগ্ন"),
        "Zindabazar" to BusStopInfo("Zindabazar", "জিন্দাবাজার", "Zindabazar", "জিন্দাবাজার কেন্দ্রীয় পয়েন্ট"),
        "Rikabibazar" to BusStopInfo("Rikabibazar", "রিকাবীবাজার", "Rikabibazar", "রিকাবীবাজার পয়েন্ট ও জেলা স্টেডিয়াম গেইট"),
        "Osmani Shishu Udyan" to BusStopInfo("Osmani Shishu Udyan", "ওসমানী শিশু উদ্যান", "Shishu Udyan", "ধোপাদিঘীরপাড় ওসমানী শিশু উদ্যান গেইট"),
        "Bondor Point" to BusStopInfo("Bondor Point", "বন্দর পয়েন্ট", "Bondor Point", "বন্দরবাজার সিটি পয়েন্ট"),
        "Court Point" to BusStopInfo("Court Point", "কোর্ট পয়েন্ট", "Court Point", "জজ কোর্ট ও মধুবন মার্কেট সংলগ্ন"),
        "Taltala" to BusStopInfo("Taltala", "তালতলা", "Taltala", "তালতলা পয়েন্ট ও ফায়ার সার্ভিস মোড়"),
        "Sheikhghat Point" to BusStopInfo("Sheikhghat Point", "শেখঘাট পয়েন্ট", "Sheikhghat", "শেখঘাট জিতু মিয়ার পয়েন্ট"),
        "Kadamtali" to BusStopInfo("Kadamtali", "কদমতলী", "Kadamtali", "কদমতলী পয়েন্ট ও কেন্দ্রীয় বাস টার্মিনাল")
    )

    val STOP_OPTIONS = listOf(
        "Modina Market", "Subidbazar", "Ambarkhana", "Rikabibazar", "Chouhatta", "Zindabazar",
        "Eidgah", "Naiorpul", "Kumarpara", "Shibgonj", "Tilagor", "Baluchor",
        "Lakkatura", "Kadamtali", "Bondor Point", "Jail Road", "Nayasarak Point",
        "Court Point", "Taltala", "Sheikhghat Point", "Osmani Shishu Udyan"
    )

    private val EDGE_MINS = mapOf(
        "Campus|Modina Market" to 6,
        "Campus|Subidbazar" to 10,
        "Campus|Ambarkhana" to 15,
        "Campus|Rikabibazar" to 14,
        "Modina Market|Subidbazar" to 4,
        "Modina Market|Ambarkhana" to 9,
        "Subidbazar|Ambarkhana" to 6,
        "Subidbazar|Rikabibazar" to 5,
        "Ambarkhana|Lakkatura" to 7,
        "Ambarkhana|Eidgah" to 6,
        "Ambarkhana|Chouhatta" to 6,
        "Eidgah|Baluchor" to 5,
        "Eidgah|Kumarpara" to 6,
        "Baluchor|Tilagor" to 6,
        "Tilagor|Shibgonj" to 5,
        "Shibgonj|Naiorpul" to 6,
        "Naiorpul|Kumarpara" to 4,
        "Naiorpul|Jail Road" to 4,
        "Naiorpul|Kadamtali" to 9,
        "Naiorpul|Osmani Shishu Udyan" to 4,
        "Kumarpara|Chouhatta" to 5,
        "Jail Road|Nayasarak Point" to 3,
        "Jail Road|Chouhatta" to 4,
        "Nayasarak Point|Chouhatta" to 4,
        "Chouhatta|Rikabibazar" to 5,
        "Chouhatta|Zindabazar" to 4,
        "Rikabibazar|Sheikhghat Point" to 4,
        "Osmani Shishu Udyan|Bondor Point" to 4,
        "Bondor Point|Court Point" to 3,
        "Court Point|Taltala" to 4,
        "Taltala|Sheikhghat Point" to 4
    )

    private fun segMins(a: String, b: String): Int =
        EDGE_MINS["$a|$b"] ?: EDGE_MINS["$b|$a"] ?: 5

    private fun withEtas(trip: BusTrip): BusTrip {
        var acc = trip.minsFromMidnight
        val etas = trip.stops.mapIndexed { idx, stop ->
            if (idx > 0) acc += segMins(trip.stops[idx - 1], stop)
            BusStopEta(stop, acc)
        }
        return trip.copy(etas = etas)
    }

    val BUS_TRIPS: List<BusTrip> = listOf(
        // Morning City -> Campus
        BusTrip("t_az_0825", "টাটা বাস · সি. মে. স ১১-০০১৪", "মোঃ আজির উদ্দিন", "to-campus", 8 * 60 + 25, "8:25 AM", "সকাল ৮:২৫", "ক্যাম্পাস থেকে ৭:৪৫", "", "morning", listOf("Tilagor", "Shibgonj", "Naiorpul", "Kumarpara", "Eidgah", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_fh_0825", "টাটা বাস · সি. মে. স ১১-০০১৩", "মোঃ ফরহাদ হোসেন", "to-campus", 8 * 60 + 25, "8:25 AM", "সকাল ৮:২৫", "ক্যাম্পাস থেকে ৭:৫০", "", "morning", listOf("Tilagor", "Shibgonj", "Naiorpul", "Kumarpara", "Eidgah", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_mn_0825", "টাটা বাস · সি. মে. স ১১-০০০২", "মোহাম্মদ মনসুর", "to-campus", 8 * 60 + 25, "8:25 AM", "সকাল ৮:২৫", "ক্যাম্পাস থেকে ৭:৪৫", "", "morning", listOf("Kadamtali", "Naiorpul", "Kumarpara", "Chouhatta", "Ambarkhana", "Subidbazar", "Modina Market", "Campus")),
        BusTrip("t_shb_0830", "টাটা বাস · সিলেট. স ১১-০০১১", "মোঃ শিব্বির আহমদ", "to-campus", 8 * 60 + 30, "8:30 AM", "সকাল ৮:৩০", "ক্যাম্পাস থেকে ৭:৫০", "", "morning", listOf("Naiorpul", "Jail Road", "Nayasarak Point", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_shn_0830", "মিতসুবিশি · সিলেট. চ ০৮-০০০১", "মোঃ শাহিন মিয়া", "to-campus", 8 * 60 + 30, "8:30 AM", "সকাল ৮:৩০", "ক্যাম্পাস থেকে ৭:৫০", "", "morning", listOf("Naiorpul", "Jail Road", "Nayasarak Point", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_shd_0830", "টাটা বাস · সিলেট. চ ০৮-০০০৩", "সাহেদ আহমদ", "to-campus", 8 * 60 + 30, "8:30 AM", "সকাল ৮:৩০", "ক্যাম্পাস থেকে ৭:৪৫", "", "morning", listOf("Lakkatura", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_sr_0830", "টাটা বাস · সি. মে. স ১১-০০০১", "মোঃ শাহেদুর রহমান", "to-campus", 8 * 60 + 30, "8:30 AM", "সকাল ৮:৩০", "ক্যাম্পাস থেকে ৭:৪৫", "", "morning", listOf("Osmani Shishu Udyan", "Bondor Point", "Court Point", "Taltala", "Sheikhghat Point", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_ab_0835", "টাটা বাস · সিলেট স ১১-০০০৪", "মোঃ আবজল মিয়া", "to-campus", 8 * 60 + 35, "8:35 AM", "সকাল ৮:৩৫", "ক্যাম্পাস থেকে ৭:৫০", "", "morning", listOf("Eidgah", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_dh_0835", "টাটা বাস · সি. মে. স ১১-০০০৪", "ধীরেন দাস", "to-campus", 8 * 60 + 35, "8:35 AM", "সকাল ৮:৩৫", "ক্যাম্পাস থেকে ৭:৫০", "", "morning", listOf("Eidgah", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_mn_0925", "টাটা বাস · সি. মে. স ১১-০০০২", "মোহাম্মদ মনসুর", "to-campus", 9 * 60 + 25, "9:25 AM", "সকাল ৯:২৫", "ক্যাম্পাস থেকে ৮:৫০", "", "morning", listOf("Tilagor", "Shibgonj", "Naiorpul", "Kumarpara", "Eidgah", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_shn_0930", "মিতসুবিশি · সিলেট. চ ০৮-০০০১", "মোঃ শাহিন মিয়া", "to-campus", 9 * 60 + 30, "9:30 AM", "সকাল ৯:৩০", "ক্যাম্পাস থেকে ৮:৫০", "", "morning", listOf("Naiorpul", "Jail Road", "Nayasarak Point", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_rh_0930", "বাস · সি. মে. স ১১-০০২৩", "রাহাত আহমদ", "to-campus", 9 * 60 + 30, "9:30 AM", "সকাল ৯:৩০", "ক্যাম্পাস থেকে ৮:৫০", "", "morning", listOf("Lakkatura", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_dh_0935", "টাটা বাস · সি. মে. স ১১-০০০৪", "ধীরেন দাস", "to-campus", 9 * 60 + 35, "9:35 AM", "সকাল ৯:৩৫", "ক্যাম্পাস থেকে ৯:০০", "", "morning", listOf("Eidgah", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_sr_0935", "টাটা বাস · সি. মে. স ১১-০০০১", "মোঃ শাহেদুর রহমান", "to-campus", 9 * 60 + 35, "9:35 AM", "সকাল ৯:৩৫", "ক্যাম্পাস থেকে ৯:০০", "", "morning", listOf("Eidgah", "Ambarkhana", "Subidbazar", "Campus")),
        // 1:10 PM Campus -> City
        BusTrip("t_az_1310", "টাটা বাস · সি. মে. স ১১-০০১৪", "মোঃ আজির উদ্দিন", "from-campus", 13 * 60 + 10, "1:10 PM", "বেলা ১:১০", "", "", "noon", listOf("Campus", "Ambarkhana", "Eidgah", "Baluchor", "Tilagor", "Shibgonj", "Naiorpul", "Kumarpara", "Chouhatta", "Rikabibazar", "Campus")),
        BusTrip("t_fh_1310", "টাটা বাস · সি. মে. স ১১-০০১৩", "মোঃ ফরহাদ হোসেন", "from-campus", 13 * 60 + 10, "1:10 PM", "বেলা ১:১০", "", "", "noon", listOf("Campus", "Ambarkhana", "Eidgah", "Baluchor", "Tilagor", "Shibgonj", "Naiorpul", "Kumarpara", "Chouhatta", "Rikabibazar", "Campus")),
        BusTrip("t_shb_1310", "টাটা বাস · সিলেট. স ১১-০০১১", "মোঃ শিব্বির আহমদ", "from-campus", 13 * 60 + 10, "1:10 PM", "বেলা ১:১০", "", "", "noon", listOf("Campus", "Subidbazar", "Rikabibazar", "Chouhatta", "Kumarpara", "Naiorpul", "Jail Road", "Chouhatta", "Rikabibazar", "Campus")),
        BusTrip("t_shd_1310", "টাটা বাস · সিলেট. চ ০৮-০০০৩", "সাহেদ আহমদ", "from-campus", 13 * 60 + 10, "1:10 PM", "বেলা ১:১০", "", "", "noon", listOf("Campus", "Modina Market", "Ambarkhana", "Lakkatura", "Campus")),
        BusTrip("t_sy_1310", "টাটা বাস · সি. মে. স ১১-০০০৩", "মোঃ সায়েক আহমদ", "from-campus", 13 * 60 + 10, "1:10 PM", "বেলা ১:১০", "", "", "noon", listOf("Campus", "Modina Market", "Ambarkhana", "Eidgah", "Campus")),
        BusTrip("t_ab_1310", "টাটা বাস · সিলেট স ১১-০০০৪", "মোঃ আবজল মিয়া", "from-campus", 13 * 60 + 10, "1:10 PM", "বেলা ১:১০", "", "", "noon", listOf("Campus", "Ambarkhana", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_rh_1310", "বাস · সি. মে. স ১১-০০২৩", "রাহাত আহমদ", "from-campus", 13 * 60 + 10, "1:10 PM", "বেলা ১:১০", "", "", "noon", listOf("Campus", "Modina Market", "Ambarkhana", "Eidgah", "Campus")),
        BusTrip("t_shm_1310", "টাটা বাস · সিলেট. স ১১-০০০৯", "মোঃ শাহেদ মিয়া", "from-campus", 13 * 60 + 10, "1:10 PM", "বেলা ১:১০", "", "", "noon", listOf("Campus", "Modina Market", "Ambarkhana", "Eidgah", "Campus")),
        // 4:20 PM Campus -> City
        BusTrip("t_az_1620", "টাটা বাস · সি. মে. স ১১-০০১৪", "মোঃ আজির উদ্দিন", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Ambarkhana", "Eidgah", "Baluchor", "Tilagor", "Shibgonj", "Naiorpul", "Kumarpara", "Chouhatta", "Rikabibazar", "Campus")),
        BusTrip("t_fh_1620", "টাটা বাস · সি. মে. স ১১-০০১৩", "মোঃ ফরহাদ হোসেন", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Ambarkhana", "Eidgah", "Baluchor", "Tilagor", "Shibgonj", "Naiorpul", "Kumarpara", "Chouhatta", "Rikabibazar", "Campus")),
        BusTrip("t_shb_1620", "টাটা বাস · সিলেট. স ১১-০০১১", "মোঃ শিব্বির আহমদ", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Modina Market", "Subidbazar", "Rikabibazar", "Chouhatta", "Kumarpara", "Naiorpul", "Osmani Shishu Udyan", "Bondor Point", "Court Point", "Taltala", "Sheikhghat Point", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_shn_1620", "মিতসুবিশি · সিলেট. চ ০৮-০০০১", "মোঃ শাহিন মিয়া", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Subidbazar", "Ambarkhana", "Eidgah", "Kumarpara", "Naiorpul", "Kadamtali", "Campus")),
        BusTrip("t_shd_1620", "টাটা বাস · সিলেট. চ ০৮-০০০৩", "সাহেদ আহমদ", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Modina Market", "Ambarkhana", "Lakkatura", "Campus")),
        BusTrip("t_mn_1620", "টাটা বাস · সি. মে. স ১১-০০০২", "মোহাম্মদ মনসুর", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Ambarkhana", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_ab_1620", "টাটা বাস · সিলেট স ১১-০০০৪", "মোঃ আবজল মিয়া", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Modina Market", "Ambarkhana", "Eidgah", "Campus")),
        BusTrip("t_rh_1620", "বাস · সি. মে. স ১১-০০২৩", "রাহাত আহমদ", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Modina Market", "Ambarkhana", "Eidgah", "Campus")),
        BusTrip("t_dh_1620", "টাটা বাস · সি. মে. স ১১-০০০৪", "ধীরেন দাস", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Modina Market", "Ambarkhana", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_sr_1620", "টাটা বাস · সি. মে. স ১১-০০০১", "মোঃ শাহেদুর রহমান", "from-campus", 16 * 60 + 20, "4:20 PM", "বিকাল ৪:২০", "", "", "afternoon", listOf("Campus", "Ambarkhana", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        // 5:10 PM & 5:40 PM
        BusTrip("t_zin_1710", "ছাত্র/ছাত্রী বাস · ক্যাম্পাস → জিন্দাবাজার", "নিয়মিত বিকাল ট্রিপ", "from-campus", 17 * 60 + 10, "5:10 PM", "বিকাল ৫:১০", "", "জিন্দাবাজার ট্রিপ", "late-afternoon", listOf("Campus", "Modina Market", "Subidbazar", "Rikabibazar", "Chouhatta", "Zindabazar")),
        BusTrip("t_ch_1740", "পর্যায়ক্রমে ০২টি বাস", "রোস্টার রোটেশন ট্রিপ", "to-campus", 17 * 60 + 40, "5:40 PM", "বিকাল ৫:৪০", "", "চৌহাট্টা → ক্যাম্পাস", "late-afternoon", listOf("Chouhatta", "Rikabibazar", "Subidbazar", "Modina Market", "Campus")),
        // 7:10 PM & 8:10 PM
        BusTrip("t_shn_1910", "মিতসুবিশি · সিলেট. চ ০৮-০০০১", "মোঃ শাহিন মিয়া", "from-campus", 19 * 60 + 10, "7:10 PM", "রাত ৭:১০", "", "", "evening", listOf("Campus", "Ambarkhana", "Eidgah", "Baluchor", "Tilagor", "Shibgonj", "Naiorpul", "Kumarpara", "Eidgah", "Ambarkhana", "Subidbazar", "Campus")),
        BusTrip("t_shm_1910", "টাটা বাস · সিলেট. স ১১-০০০৯", "মোঃ শাহেদ মিয়া", "from-campus", 19 * 60 + 10, "7:10 PM", "রাত ৭:১০", "", "", "evening", listOf("Campus", "Modina Market", "Ambarkhana", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_shd_2010", "টাটা বাস · সিলেট. চ ০৮-০০০৩", "সাহেদ আহমদ", "from-campus", 20 * 60 + 10, "8:10 PM", "রাত ৮:১০", "", "লাইব্রেরী ট্রিপ", "evening", listOf("Campus", "Ambarkhana", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus")),
        BusTrip("t_sy_2010", "টাটা বাস · সি. মে. স ১১-০০০৩", "মোঃ সায়েক আহমদ", "from-campus", 20 * 60 + 10, "8:10 PM", "রাত ৮:১০", "", "লাইব্রেরী ট্রিপ", "evening", listOf("Campus", "Ambarkhana", "Chouhatta", "Rikabibazar", "Subidbazar", "Campus"))
    ).map(::withEtas)

    val CALENDAR_EVENTS = listOf(
        AcademicCalendarEvent("2026-11-07", "2026-11-07", "জাতীয় বিপ্লব ও সংহতি দিবস", "National Revolution & Solidarity Day"),
        AcademicCalendarEvent("2026-12-14", "2026-12-14", "শহীদ বুদ্ধিজীবী দিবস", "Martyred Intellectuals Day"),
        AcademicCalendarEvent("2026-12-16", "2026-12-16", "বিজয় দিবস", "Victory Day"),
        AcademicCalendarEvent("2026-12-20", "2026-12-31", "শীতকালীন অবকাশ, বড়দিন", "Winter Vacation & Christmas"),
        AcademicCalendarEvent("2027-01-10", "2027-01-10", "শব-ই-মিরাজ", "Shab-e-Meraj", true),
        AcademicCalendarEvent("2027-01-24", "2027-01-24", "শব-ই-বরাত", "Shab-e-Barat", true),
        AcademicCalendarEvent("2027-02-11", "2027-02-11", "সরস্বতী পূজা", "Saraswati Puja", true),
        AcademicCalendarEvent("2027-02-21", "2027-02-21", "আন্তর্জাতিক মাতৃভাষা দিবস", "International Mother Language Day"),
        AcademicCalendarEvent("2027-02-28", "2027-03-16", "শব-ই-ক্বদর, ঈদ-উল-ফিতর (অফিস ও ক্লাস ছুটি)", "Shab-e-Qadr & Eid-ul-Fitr Holiday", true),
        AcademicCalendarEvent("2027-03-26", "2027-03-26", "মহান স্বাধীনতা দিবস", "Independence Day"),
        AcademicCalendarEvent("2027-03-28", "2027-03-28", "ইস্টার সানডে", "Easter Sunday"),
        AcademicCalendarEvent("2027-04-14", "2027-04-14", "বাংলা নববর্ষ", "Pohela Boishakh"),
        AcademicCalendarEvent("2027-04-26", "2027-04-26", "হযরত শাহজালাল (র.) এর ওফাত দিবস", "Urs of Hazrat Shahjalal (R.)", true),
        AcademicCalendarEvent("2027-05-01", "2027-05-01", "মে দিবস", "May Day"),
        AcademicCalendarEvent("2027-05-11", "2027-05-20", "ঈদ-উল-আযহা", "Eid-ul-Adha", true),
        AcademicCalendarEvent("2027-05-20", "2027-05-20", "বৌদ্ধ পূর্ণিমা", "Buddha Purnima", true),
        AcademicCalendarEvent("2027-05-23", "2027-06-03", "গ্রীষ্মকালীন ছুটি (অফিস ও ক্লাস ছুটি)", "Summer Vacation"),
        AcademicCalendarEvent("2027-06-26", "2027-06-26", "পবিত্র আশুরা (মহরম)", "Holy Ashura", true)
    )

    val GALLERY_PHOTOS = listOf(
        GalleryPhotoItem("g01.webp", "ফিল্ড ট্রিপ", "Field Trip", "ANS Field Trip 2026"),
        GalleryPhotoItem("g02.webp", "ফিল্ড ট্রিপ", "Field Trip", "Field Trip"),
        GalleryPhotoItem("g03.webp", "ক্লাস ও ল্যাব", "Class & Lab", "PLS Last Class"),
        GalleryPhotoItem("g04.webp", "ফুটবল", "Football", "In Football Tournament 2026"),
        GalleryPhotoItem("g05.webp", "ফুটবল", "Football", "Genesis 22 Football Team"),
        GalleryPhotoItem("g06.webp", "ফিল্ড ট্রিপ", "Field Trip", "New Zeeland Tour"),
        GalleryPhotoItem("g07.webp", "ক্লাস ও ল্যাব", "Class & Lab", "Last Chemistry Lab"),
        GalleryPhotoItem("g08.webp", "ফুটবল", "Football", "Friendly Football match in Turf"),
        GalleryPhotoItem("g09.webp", "ব্যাচ", "Batch", "Genesis 22nd Batch"),
        GalleryPhotoItem("g10.webp", "ফুটবল", "Football", "Genesis Football Team"),
        GalleryPhotoItem("g11.webp", "ব্যাচ", "Batch", "GEB-22nd Batch")
    )

    val SUST_GRADING_SCALE = listOf(
        "A+" to 4.00,
        "A" to 3.75,
        "A-" to 3.50,
        "B+" to 3.25,
        "B" to 3.00,
        "B-" to 2.75,
        "C+" to 2.50,
        "C" to 2.25,
        "C-" to 2.00,
        "F" to 0.00
    )

    val SYLHET_RESIDENCES = listOf(
        "Modina Market", "Subidbazar", "Ambarkhana", "Bagbari", "Pathantula",
        "Tilagor", "Shibgonj", "Chouhatta", "Zindabazar", "Rikabibazar",
        "Naiorpul", "Akhalia", "SUST Campus Hall", "Shahjalal Hall",
        "Bangabandhu Hall", "Syed Mujtaba Ali Hall", "Begum Sirajunnesa Chowdhury Hall",
        "Jahanara Imam Hall", "Begum Fazilatunnesa Mujib Hall", "__CUSTOM__"
    )

    val BD_DISTRICTS = listOf(
        "Sylhet", "Dhaka", "Chattogram", "Rajshahi", "Khulna", "Barishal", "Rangpur", "Mymensingh",
        "Cumilla", "Bogura", "Noakhali", "Feni", "Brahmanbaria", "Gazipur", "Narayanganj",
        "Tangail", "Moulvibazar", "Habiganj", "Sunamganj", "Kishoreganj", "Narsingdi", "Cox's Bazar",
        "Jessore", "Dinajpur", "Kushtia", "Pabna", "Sirajganj", "Faridpur", "Jamalpur"
    )
}
