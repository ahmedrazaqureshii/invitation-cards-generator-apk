package com.ahmed.invitationcards;

import android.graphics.Color;

public class Templates {

    public static class T {
        public final String name, category;
        public final int bg1, bg2, ink, accent, muted, flower, flower2, leaf, style;
        public final boolean serif;
        public final String eyebrow, title, names, message, date, time, venue, rsvp;
        T(String name, String category, String bg1, String bg2, String ink,
          String accent, String muted, String flower, String flower2, String leaf,
          int style, boolean serif,
          String eyebrow, String title, String names, String message,
          String date, String time, String venue, String rsvp) {
            this.name = name; this.category = category;
            this.bg1 = Color.parseColor(bg1); this.bg2 = Color.parseColor(bg2);
            this.ink = Color.parseColor(ink); this.accent = Color.parseColor(accent);
            this.muted = Color.parseColor(muted);
            this.flower = Color.parseColor(flower);
            this.flower2 = Color.parseColor(flower2);
            this.leaf = Color.parseColor(leaf);
            this.style = style; this.serif = serif;
            this.eyebrow = eyebrow; this.title = title; this.names = names;
            this.message = message; this.date = date; this.time = time;
            this.venue = venue; this.rsvp = rsvp;
        }
    }
    // style: 0 floral corners, 1 ornate border, 2 floral arch, 3 minimal,
    // 4 balloons, 5 side band, 6 wreath, 7 watercolour, 8 garland,
    // 9 mihrab arch, 10 hearts, 11 peacock, 12 bottom floral,
    // 13 house, 14 lantern moon, 15 colour border, 16 baby rainbow
    public static final T[] ALL = new T[]{
        new T("Floral Arch Wedding","Wedding","#FFFBF4","#F7EFE3","#3A332A","#B9975B","#7A6A52","#E8A7B8","#A9C6E8","#8FA98A",2,true,
            "JOIN US AS WE BEGIN OUR","Life Together","Ayesha & Ahmed","Are getting married, reception to follow the ceremony","Saturday, 14 February 2027","7:00 PM","Pearl Continental, Karachi","RSVP: 0300 1234567"),
        new T("Pink Floral Save the Date","Wedding","#FFF7F8","#FDECEF","#6B1F3A","#C94F7C","#8A5A68","#E86A92","#F4B8C9","#7FA37A",12,true,
            "SAVE THE DATE","We Invite You To Our Wedding","Fatima & Ali","We want to share happiness with our loved ones. Come and celebrate our wedding","Sunday, 21 February 2027","8:00 PM","Beach Luxury Hotel, Karachi","RSVP: 0301 2345678"),
        new T("Emerald Nikah","Wedding","#0E3B2E","#14532D","#FFF7E0","#D4AF37","#C9D6C5","#E8D9A8","#C9A86A","#7FA37A",9,true,
            "BISMILLAH IR-RAHMAN IR-RAHEEM","Nikah Invitation","Maryam & Usman","With the blessings of Allah, we invite you to our Nikah ceremony","Friday, 5 March 2027","After Maghrib","Jamia Masjid, Clifton, Karachi","RSVP: 0321 3456789"),
        new T("Blue Floral Wedding","Wedding","#FFFFFF","#EFF4FA","#1E3A5C","#7FA8C9","#5F748C","#5B8CC0","#B9D2EC","#8FA98A",0,true,
            "WEDDING RECEPTION","Inviting You To Attend Our","Zainab & Hamza","Join us as we exchange vows and celebrate with family and friends","Saturday, 13 March 2027","7:30 PM","Movenpick Hotel, Karachi","RSVP: 0333 4567890"),
        new T("Black Gold Wedding","Wedding","#0D0D0D","#1C1A17","#E9C979","#C9A227","#C4BBA3","#D4AF37","#8C2B2B","#6E5E2E",1,true,
            "YOU ARE INVITED TO OUR WEDDING","Save The Date","Hira & Bilal","An evening of love, dinner and celebration awaits you","Saturday, 20 March 2027","8:00 PM","Avari Towers, Karachi","RSVP: 0345 5678901"),
        new T("Sage Garden Wedding","Wedding","#F7F9F1","#E6EEDB","#2F4028","#7C9A6D","#5F7260","#E8B7C3","#F2D8A7","#7C9A6D",8,true,
            "YOU ARE INVITED TO CELEBRATE","Garden Wedding","Noor & Hassan","Under the open sky, surrounded by the people we love most","Sunday, 28 March 2027","5:00 PM","Frere Hall Gardens, Karachi","RSVP: 0300 6789012"),
        new T("Navy Floral Wedding","Wedding","#0F2145","#162E5C","#F5EFE0","#C9A86A","#B9C2D6","#7FA8D9","#E8B7C3","#5F7FA3",0,true,
            "TOGETHER WITH THEIR FAMILIES","Wedding Invitation","Iqra & Omar","Dinner, music and celebration under the evening sky","Saturday, 3 April 2027","8:30 PM","DHA Golf Club, Karachi","RSVP: 0322 7890123"),
        new T("Rose Lantern Wedding","Wedding","#FFF8F4","#FBE9E2","#6E2434","#B03050","#87605F","#C94F6D","#EFA8B8","#8FA98A",0,true,
            "WITH JOYFUL HEARTS, WE INVITE YOU","To Celebrate The Wedding Of","Amna & Saad","Come share in our love, laughter and happiness on this special day","Sunday, 11 April 2027","6:00 PM","Sea View, Clifton, Karachi","RSVP: 0331 8901234"),
        new T("Lavender Wreath Wedding","Wedding","#FBF8FF","#EFE7FB","#4A3570","#8B6FC7","#6E6190","#A98BD4","#D9C6F2","#8FA98A",6,true,
            "HAPPY WEDDING","You Are Invited","Mahnoor & Daniyal","A dreamy evening of vows, dinner and dancing","Saturday, 17 April 2027","7:00 PM","Ramada Plaza, Karachi","RSVP: 0302 9012345"),
        new T("Mihrab Walima","Wedding","#FFFBF2","#F3E7D3","#4A2C1A","#8C5A2B","#7A6250","#C97B7B","#E8B7A7","#7FA37A",9,true,
            "PLEASE JOIN US IN CELEBRATING","Walima Invitation","Ayesha & Ahmed","Please join us for dinner to celebrate the newly married couple","Sunday, 15 February 2027","8:00 PM","Pearl Continental, Karachi","RSVP: 0300 1234567"),
        new T("Black Gold Balloons","Birthday","#171717","#26221C","#FFFFFF","#D4AF37","#D8C9A3","#C1272D","#D4AF37","#8C2B2B",4,false,
            "YOU ARE INVITED TO A","Birthday Party","Ahmed Turns 25","Good food, great music and the best people. Do not miss it","Saturday, 9 January 2027","8:00 PM","Cafe Flo, Clifton, Karachi","RSVP: 0300 1112233"),
        new T("Blush Floral Birthday","Birthday","#FFF5F8","#FFE3EE","#8A1F4D","#D6336C","#8A5570","#E86A92","#F4B8C9","#6FA36F",12,true,
            "HAPPY BIRTHDAY","Please Join Us","Sara Turns 21","Cake, flowers and dancing. Bring your party mood","Friday, 15 January 2027","7:00 PM","Dolmen Mall Party Hall, Karachi","RSVP: 0301 2223344"),
        new T("Blue Balloons Birthday","Birthday","#EFF6FF","#DCEEFF","#17365E","#2F7CD6","#54708F","#2F7CD6","#7FB3E8","#F2C14E",4,false,
            "YOU ARE INVITED","Birthday Party","Ali Turns 10","Games, cake and lots of fun for everyone","Sunday, 24 January 2027","4:00 PM","Fun City, LuckyOne Mall, Karachi","RSVP: 0321 3334455"),
        new T("Red Heart Birthday","Birthday","#2B0A12","#571C2A","#FFFFFF","#E63950","#E3C7C7","#D62839","#FF8FA3","#8C2B2B",10,true,
            "WITH LOVE, YOU ARE INVITED","Birthday Dinner","Bilal Turns 30","Dress sharp and join us for an elegant evening","Saturday, 30 January 2027","9:00 PM","Okra Restaurant, Karachi","RSVP: 0333 4445566"),
        new T("Cake and Balloons","Birthday","#FFFBF0","#FFF0D6","#7A3B12","#E86A2C","#8A7150","#F2994A","#E86A92","#7FB069",4,false,
            "YOU ARE INVITED TO","Birthday Party","Zoya Turns 5","Balloons, face paint, cake and endless giggles","Sunday, 7 February 2027","3:00 PM","Home Garden, DHA Phase 6, Karachi","RSVP: 0345 5556677"),
        new T("Floral Brunch Birthday","Birthday","#FFF7F0","#FBE3D3","#4E2E20","#C97B5A","#87685A","#E8A7B8","#F2C9A7","#8FA98A",8,true,
            "PLEASE JOIN US FOR A","Birthday Brunch","Fatima Turns 40","A relaxed brunch with flowers, tea and loved ones","Saturday, 6 February 2027","11:00 AM","Xanders Cafe, Karachi","RSVP: 0300 6667788"),
        new T("Engagement Wreath","Celebration","#FFFCF5","#F3EFE2","#3D4A35","#8FA98A","#6E7A62","#E8B7C3","#F2D8A7","#8FA98A",6,true,
            "ENGAGEMENT CEREMONY","She Said Yes","Hira & Bilal","Join us as we celebrate the beginning of forever","Sunday, 31 January 2027","7:00 PM","Beach Luxury Hotel, Karachi","RSVP: 0322 7778899"),
        new T("Red Hearts Anniversary","Celebration","#FFFFFF","#FFF3F3","#2B2B2B","#C1272D","#7A5A5A","#D62839","#FF8FA3","#C1272D",10,true,
            "HAPPY ANNIVERSARY","25 Years Of Love","Mr & Mrs Khan","Celebrating twenty five beautiful years together","Saturday, 13 February 2027","8:00 PM","Avari Towers, Karachi","RSVP: 0331 8889900"),
        new T("Ruby Rose Anniversary","Celebration","#FFF8F6","#F9E2DC","#571C1C","#B03030","#845050","#B03050","#E8A7B8","#7FA37A",0,true,
            "40 YEARS TOGETHER","Ruby Anniversary","Mr & Mrs Ahmed","Four decades of love, family and memories","Sunday, 14 February 2027","7:30 PM","Movenpick Hotel, Karachi","RSVP: 0302 9990011"),
        new T("Mehndi Colour Night","Celebration","#FFF8E1","#FFEFC2","#4A3A08","#2E7D32","#6E5E2E","#E86A92","#F2994A","#2E7D32",15,false,
            "DHOLKI, MUSIC AND DANCE","Mehndi Night","Ayesha Ki Mehndi","Wear your brightest colours and bring your dance moves","Thursday, 11 February 2027","8:00 PM","Home Lawn, PECHS, Karachi","RSVP: 0300 1234567"),
        new T("Haldi Peacock","Celebration","#FFFCF0","#FFF3D0","#6E4A08","#C9972B","#7A6828","#F2C14E","#F2994A","#1F7A7A",11,true,
            "WE REQUEST YOUR GRACIOUS PRESENCE","Haldi Ceremony","Fatima Ki Haldi","Marigolds, turmeric and lots of laughter","Wednesday, 10 February 2027","11:00 AM","Home Garden, Gulshan, Karachi","RSVP: 0301 2345678"),
        new T("Baby Girl Pink","Family","#FFF5F8","#FFE0EC","#7A2447","#D6336C","#8A5A70","#E86A92","#F4B8C9","#D6336C",10,true,
            "IT IS A GIRL","Baby Shower","For Maryam","Join us for tea, games and sweet wishes for the baby","Saturday, 20 February 2027","4:00 PM","Cafe Aylanto, Karachi","RSVP: 0321 1112233"),
        new T("Baby Boy Blue","Family","#F4F9FF","#DFF0FF","#17365E","#2F7CD6","#58748F","#7FB3E8","#B9D2EC","#F2C14E",16,true,
            "IT IS A BOY","Baby Shower","For Zainab","An afternoon of love and blessings for mother and baby","Sunday, 21 February 2027","4:00 PM","Butlers Chocolate Cafe, Karachi","RSVP: 0333 2223344"),
        new T("Aqiqah Arch","Family","#FFFCF4","#F3EAD3","#3D3220","#A68B5B","#766A52","#E8D9A8","#C9B98A","#8FA98A",9,true,
            "WITH GRATITUDE TO ALLAH","Aqiqah Invitation","Baby Yusuf","Please join us to celebrate the Aqiqah of our son","Sunday, 28 February 2027","1:00 PM","Home, North Nazimabad, Karachi","RSVP: 0345 3334455"),
        new T("Home Sweet Home","Family","#FBF7EE","#F0E7D3","#3E4A35","#7C9A6D","#6E7260","#E8A7B8","#C97B5A","#7C9A6D",13,false,
            "NEW HOME, NEW BEGINNINGS","Housewarming Party","The Ahmed Family","Come see our new home and share a meal with us","Saturday, 6 March 2027","6:00 PM","House 12, DHA Phase 8, Karachi","RSVP: 0300 4445566"),
        new T("Corporate Gala","Events","#101828","#1C2A44","#F2EFE6","#C9A86A","#AEB8C9","#C9A86A","#7FA8C9","#5F7FA3",3,false,
            "YOU ARE INVITED TO THE","Annual Gala Dinner","TechNova Pakistan","An evening of awards, networking and fine dining","Friday, 19 March 2027","7:00 PM","Pearl Continental, Karachi","RSVP: events@technova.pk"),
        new T("Blue Summit","Events","#EFF6FF","#D8E9FF","#122A4A","#2563EB","#4A6585","#7FB3E8","#B9D2EC","#2563EB",7,false,
            "JOIN INDUSTRY LEADERS AT","Digital Summit 2027","SEO and Marketing Conference","Keynotes, panels and hands on workshops all day","Saturday, 27 March 2027","9:00 AM","Expo Centre, Karachi","Register: summit.example.pk"),
        new T("Eid Lantern Gold","Events","#FFFBEC","#F7EBC8","#14532D","#B9975B","#6E7A52","#E8D9A8","#C9A86A","#2E7D32",14,true,
            "EID MUBARAK","Eid Dinner Invitation","The Qureshi Family","Join us for Eid dinner and sweet celebrations","Saturday, 20 March 2027","8:00 PM","Home, Clifton, Karachi","RSVP: 0300 5556677"),
        new T("Ramadan Iftar Night","Events","#1B2340","#2A3560","#FFF3D6","#D4AF37","#B9C0D9","#E8D9A8","#C9A86A","#7FA37A",14,true,
            "YOU ARE INVITED TO","Ramadan Iftar","Hosted by Ahmed Raza","Break your fast with us and share the blessings of Ramadan","Friday, 12 March 2027","At Maghrib","Home, PECHS, Karachi","RSVP: 0300 6667788"),
        new T("Graduation Gold","Events","#141414","#262626","#FFF6DE","#D4AF37","#C4BBA3","#D4AF37","#FFF3D6","#8C7A3A",5,false,
            "THE FUTURE BEGINS NOW","Graduation Party","Class of 2027","Celebrating hard work, friendships and new beginnings","Saturday, 10 April 2027","7:00 PM","Sir Syed University, Karachi","RSVP: 0322 7778899"),
    };

    public static final String[] CATEGORIES = {"All","Wedding","Birthday","Celebration","Family","Events"};
}
