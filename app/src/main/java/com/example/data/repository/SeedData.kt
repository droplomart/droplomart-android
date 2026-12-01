package com.example.data.repository

import com.example.data.model.BrandItem
import com.example.data.model.CategoryItem
import com.example.data.model.Coupon
import com.example.data.model.DeliveryZone
import com.example.data.model.Order
import com.example.data.model.OrderItemSummary
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.ProductQA
import com.example.data.model.ProductReview
import com.example.data.model.SteadfastTrackingLog

object SeedData {

    val categories = listOf(
        CategoryItem(
            id = "10",
            name = "Kids",
            nameBn = "বাচ্চাদের পোশাক ও পণ্য",
            iconName = "child_care",
            itemCount = 2,
            bannerColorHex = 0xFFEC4899,
            imageUrl = "https://droplomart.com.bd/category/1789309828.png"
        ),
        CategoryItem(
            id = "5",
            name = "Smart Gadgets",
            nameBn = "স্মার্ট গ্যাজেটস",
            iconName = "phone_android",
            itemCount = 15,
            bannerColorHex = 0xFF006C4C,
            imageUrl = "https://droplomart.com.bd/category/1750917449.jpg"
        ),
        CategoryItem(
            id = "4",
            name = "LifeStyle",
            nameBn = "লাইফস্টাইল ও ফ্যাশন",
            iconName = "style",
            itemCount = 6,
            bannerColorHex = 0xFFF59E0B,
            imageUrl = "https://droplomart.com.bd/category/1687259245.png"
        ),
        CategoryItem(
            id = "3",
            name = "Kitchen Tools",
            nameBn = "কিচেন সরঞ্জাম",
            iconName = "kitchen",
            itemCount = 4,
            bannerColorHex = 0xFF10B981,
            imageUrl = "https://droplomart.com.bd/category/1687259161.png"
        ),
        CategoryItem(
            id = "2",
            name = "Health & Beauty",
            nameBn = "হেলথ ও বিউটি",
            iconName = "spa",
            itemCount = 6,
            bannerColorHex = 0xFFE91E63,
            imageUrl = "https://droplomart.com.bd/category/1687258461.png"
        ),
        CategoryItem(
            id = "1",
            name = "Electronic",
            nameBn = "ইলেকট্রনিক্স",
            iconName = "bolt",
            itemCount = 6,
            bannerColorHex = 0xFF3B82F6,
            imageUrl = "https://droplomart.com.bd/category/1687165234.png"
        )
    )

    val brands = listOf(
        BrandItem("joyroom", "Joyroom Official", "JOYROOM", "Electronics & Power"),
        BrandItem("hoco", "Hoco Official Store", "HOCO", "Gadgets & Accessories"),
        BrandItem("laxasfit", "Laxasfit Bangladesh", "LAXASFIT", "Smart Watches"),
        BrandItem("recrsi", "Recrsi Bangladesh", "RECRSI", "Gadgets & Accessories"),
        BrandItem("bajeal", "BAJEAL Gaming", "BAJEAL", "Gaming & Computers"),
        BrandItem("htc", "HTC Personal Care", "HTC", "Health & Beauty")
    )

    val initialProducts = listOf(
        // Real Live Products from droplomart.com
        Product(
            id = 209,
            title = "Joyroom JR-QP192 20000mAh 22.5W Fast Charging Power Bank",
            titleBn = "জয়রুম ২০০০০ এমএএইচ ফাস্ট চার্জিং পাওয়ার ব্যাংক",
            description = "Joyroom JR-QP192 20000mAh 22.5W Fast Charging Power Bank with dual input and three outputs with LED digital battery display.",
            category = "Electronics & Power",
            subCategory = "Power Banks",
            brand = "Joyroom",
            basePrice = 2500.0,
            discountPrice = 2250.0,
            rating = 4.9f,
            reviewCount = 48,
            stockCount = 480,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = true,
            flashDealEndTime = System.currentTimeMillis() + 86400000L * 2,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/2075931620pro_mainJoyroom%20JR-QP192%2020000mAh%2022.5W%20Fast%20Charging%20Power%20Bank.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Black", "White"),
            warranty = "6 Months Official Joyroom Warranty",
            sku = "joyroom-jr-qp192-20000mah-22.5w-fast-charging-power-bank"
        ),
        Product(
            id = 210,
            title = "Stainless Steel Portable Door Hanger",
            titleBn = "স্টেইনলেস স্টিল পোর্টেবল ডোর হ্যাঙ্গার",
            description = "Heavy duty rust-proof stainless steel over-the-door hooks for clothes, bags, towels and bedroom organization.",
            category = "Kitchen Tools",
            subCategory = "Home & Kitchen Organizers",
            brand = "Droplomart",
            basePrice = 990.0,
            discountPrice = 850.0,
            rating = 4.6f,
            reviewCount = 28,
            stockCount = 498,
            isFeatured = false,
            isBestSeller = true,
            isFlashDeal = false,
            flashDealEndTime = 0L,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/310988536pro_mainStainless%20Steel%20Portable%20Door%20Hanger.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Silver"),
            warranty = "7 Days Replacement Warranty",
            sku = "stainless-steel-portable-door-hanger"
        ),
        Product(
            id = 211,
            title = "Recrsi RE-NY060 200 Hours Bluetooth Neckband",
            titleBn = "রেকর্সি ২০০ ঘণ্টা ব্লুটুথ নেকব্যান্ড",
            description = "Recrsi RE-NY060 Bluetooth Neckband with extreme 200-hour battery standby, deep bass sound and magnetic earbuds.",
            category = "Gadgets & Accessories",
            subCategory = "Audio & Earphones",
            brand = "Recrsi",
            basePrice = 1050.0,
            discountPrice = 950.0,
            rating = 4.8f,
            reviewCount = 64,
            stockCount = 499,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = true,
            flashDealEndTime = System.currentTimeMillis() + 86400000L * 2,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/363565557pro_mainRecrsi%20RE-NY060%20200%20Hours%20Bluetooth%20Neckband.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Black", "Green"),
            warranty = "30 Days Official Warranty",
            sku = "recrsi-re-ny060-200-hours-bluetooth-neckband"
        ),
        Product(
            id = 212,
            title = "HTC AT 538 Rechargeable Hair and Beard Trimmer for Men",
            titleBn = "এইচটিসি হেয়ার ও বিয়ার্ড ট্রিমার",
            description = "HTC AT-538 professional rechargeable cordless hair and beard trimmer with stainless steel blades and multiple comb guides.",
            category = "Health & Beauty",
            subCategory = "Personal Grooming & Trimmers",
            brand = "HTC",
            basePrice = 750.0,
            discountPrice = 650.0,
            rating = 4.7f,
            reviewCount = 39,
            stockCount = 499,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = false,
            flashDealEndTime = 0L,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/72501084pro_mainHTC%20AT%20538%20Rechargeable%20Hair%20and%20Beard%20Trimmer%20for%20Men.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Black/Gold"),
            warranty = "6 Months Warranty",
            sku = "htc-at-538-rechargeable-hair-and-beard-trimmer-for-men"
        ),
        Product(
            id = 213,
            title = "X808 RGB Wireless Astronaut Loud Portable Bluetooth Speaker",
            titleBn = "অ্যাস্ট্রোনট আরজিবি পোর্টেবল ব্লুটুথ স্পিকার",
            description = "Cool astronaut design bluetooth speaker with vibrant RGB lighting, 360-degree stereo sound, FM radio and TF card support.",
            category = "Gadgets & Accessories",
            subCategory = "Audio & Speakers",
            brand = "Droplomart",
            basePrice = 1000.0,
            discountPrice = 940.0,
            rating = 4.8f,
            reviewCount = 52,
            stockCount = 500,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = false,
            flashDealEndTime = 0L,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/709907926pro_mainX808%20RGB%20Wireless%20Astronaut%20Loud%20Portable%20Bluetooth%20Speaker.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("White Astronaut"),
            warranty = "7 Days Replacement Warranty",
            sku = "x808-rgb-wireless-astronaut-loud-portable-bluetooth-speaker"
        ),
        Product(
            id = 214,
            title = "Multifunctional Electric Grinding Machine",
            titleBn = "মাল্টিফাংশনাল ইলেকট্রিক গ্রাইন্ডিং মেশিন",
            description = "High speed electric stainless steel grinder for coffee beans, spices, nuts, grains and dry masalas in seconds.",
            category = "Kitchen Tools",
            subCategory = "Kitchen Appliances & Grinders",
            brand = "Droplomart",
            basePrice = 1250.0,
            discountPrice = 1190.0,
            rating = 4.7f,
            reviewCount = 31,
            stockCount = 499,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = false,
            flashDealEndTime = 0L,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/1891998690pro_mainMultifunctional%20Electric%20Grinding%20Machine.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Silver"),
            warranty = "7 Days Replacement Warranty",
            sku = "multifunctional-electric-grinding-machine"
        ),
        Product(
            id = 216,
            title = "BAJEAL T350 Wired USB Gaming Keyboard & Mouse Combo for PC Desktop",
            titleBn = "গেমিং কীবোর্ড এবং মাউস কম্বো",
            description = "Ergonomic wired backlit gaming keyboard with high-precision RGB gaming mouse for PC desktop gamers.",
            category = "Gaming & Computers",
            subCategory = "Keyboards & Mice",
            brand = "BAJEAL",
            basePrice = 1550.0,
            discountPrice = 1230.0,
            rating = 4.8f,
            reviewCount = 44,
            stockCount = 500,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = false,
            flashDealEndTime = 0L,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/2109846896pro_mainBAJEAL%20T350%20Wired%20USB%20Gaming%20Keyboard%20%26%20Mouse%20Combo%20for%20PC%20Desktop.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Black RGB"),
            warranty = "6 Months Warranty",
            sku = "bajeal-t350-wired-usb-gaming-keyboard-mouse-combo"
        ),
        Product(
            id = 220,
            title = "Laxasfit K10 Ultra Smart Watch with Sim Supported",
            titleBn = "লাক্সাসফিট কে১০ আল্ট্রা স্মার্ট ওয়াচ",
            description = "Laxasfit K10 Ultra smart watch with SIM card slot, camera, calling, heart rate & fitness tracking capabilities.",
            category = "Smart Watches",
            subCategory = "Ultra Smartwatches",
            brand = "Laxasfit",
            basePrice = 1650.0,
            discountPrice = 1550.0,
            rating = 4.9f,
            reviewCount = 87,
            stockCount = 498,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = true,
            flashDealEndTime = System.currentTimeMillis() + 86400000L * 2,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/1299902337pro_mainLaxasfit%20K10%20Ultra%20Smart%20Watch%20With%20Sim%20Supported.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Orange Strap", "Black Strap"),
            warranty = "6 Months Warranty",
            sku = "laxasfit-k10-ultra-smart-watch-with-sim-supported"
        ),
        Product(
            id = 224,
            title = "Hoco W35 Max Wireless Headphone",
            titleBn = "হোকো ডব্লিউ৩৫ ম্যাক্স ওয়্যারলেস হেডফোন",
            description = "Hoco W35 Max over-ear Bluetooth wireless headphones with punchy bass, long battery life, and AUX/TF card playback.",
            category = "Audio & Earphones",
            subCategory = "Headphones",
            brand = "Hoco",
            basePrice = 1550.0,
            discountPrice = 1450.0,
            rating = 4.9f,
            reviewCount = 76,
            stockCount = 496,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = true,
            flashDealEndTime = System.currentTimeMillis() + 86400000L * 2,
            imageUrls = listOf(
                "https://droplomart.com.bd/product/images/1134173016pro_mainHoco%20W35%20Max%20Wireless%20Headphone.jpg"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Silver", "Black"),
            warranty = "30 Days Official Warranty",
            sku = "hoco-w35-max-wireless-headphone"
        ),
        Product(
            id = 225,
            title = "5-in-1 Electric Facial Cleansing Brush & Massager",
            titleBn = "৫-ইন-১ ইলেকট্রিক ফেসিয়াল ক্লিনিং ব্রাশ",
            description = "Gentle rotating facial cleansing brush that exfoliates dead skin, removes makeup residue, massages face muscles and enhances skincare glow.",
            category = "Health & Beauty",
            subCategory = "Skin Care & Beauty",
            brand = "Droplomart",
            basePrice = 850.0,
            discountPrice = 690.0,
            rating = 4.8f,
            reviewCount = 33,
            stockCount = 350,
            isFeatured = false,
            isBestSeller = true,
            isFlashDeal = true,
            flashDealEndTime = System.currentTimeMillis() + 86400000L * 2,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=600&q=80"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Pink"),
            warranty = "7 Days Replacement Warranty",
            sku = "5in1-facial-cleansing-brush"
        ),
        Product(
            id = 226,
            title = "Rechargeable Mini Electric Garlic & Spice Chopper",
            titleBn = "রিচার্জেবল মিনি ইলেকট্রিক চপার",
            description = "USB rechargeable portable electric food processor for garlic, ginger, chili, nuts and vegetables in 10 seconds.",
            category = "Kitchen Tools",
            subCategory = "Kitchen Tools & Gadgets",
            brand = "Droplomart",
            basePrice = 750.0,
            discountPrice = 590.0,
            rating = 4.7f,
            reviewCount = 41,
            stockCount = 420,
            isFeatured = false,
            isBestSeller = true,
            isFlashDeal = true,
            flashDealEndTime = System.currentTimeMillis() + 86400000L * 2,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=600&q=80"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Green", "White"),
            warranty = "7 Days Replacement Warranty",
            sku = "rechargeable-mini-electric-chopper"
        ),
        Product(
            id = 227,
            title = "Cooking Olive Oil Sprayer Bottle & Vinegar Dispenser",
            titleBn = "কুকিং অলিভ অয়েল স্প্রেয়ার বোতল ও তেল স্প্রেয়ার",
            description = "High quality transparent food grade glass oil spray bottle for cooking, BBQ, baking and salad. Uniform mist spray saves oil and promotes healthy cooking.",
            category = "Kitchen Tools",
            subCategory = "Kitchen Tools & Gadgets",
            brand = "Droplomart",
            basePrice = 650.0,
            discountPrice = 490.0,
            rating = 4.8f,
            reviewCount = 56,
            stockCount = 380,
            isFeatured = true,
            isBestSeller = true,
            isFlashDeal = true,
            flashDealEndTime = System.currentTimeMillis() + 86400000L * 2,
            imageUrls = listOf(
                "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=600&q=80"
            ),
            availableSizes = emptyList(),
            availableColors = listOf("Transparent", "Silver"),
            warranty = "7 Days Replacement Warranty",
            sku = "cooking-olive-oil-sprayer-bottle"
        )
    )

    val initialCoupons = listOf(
        Coupon(
            code = "DROPLO100",
            title = "Flat ৳100 OFF",
            description = "Get flat ৳100 off on any order above ৳1,000",
            discountType = "FIXED",
            discountValue = 100.0,
            minSpend = 1000.0,
            isActive = true
        ),
        Coupon(
            code = "EID2026",
            title = "10% Grand Festival Discount",
            description = "Save 10% up to ৳500 on all electronics & fashion items",
            discountType = "PERCENTAGE",
            discountValue = 10.0,
            minSpend = 2000.0,
            maxDiscount = 500.0,
            isActive = true
        ),
        Coupon(
            code = "FREESHIP",
            title = "Free Delivery Bangladesh",
            description = "Free express shipping for orders above ৳3,000",
            discountType = "FREE_DELIVERY",
            discountValue = 0.0,
            minSpend = 3000.0,
            isActive = true
        )
    )

    val initialReviews = listOf(
        ProductReview(
            productId = 209,
            userName = "Tanvir Ahmed (Dhanmondi, Dhaka)",
            rating = 5.0f,
            comment = "অসাধারণ পাওয়ার ব্যাংক! ২০০০০ এমএএইচ অনেকক্ষণ ব্যাকআপ দেয়। ডেলিভারি মাত্র ২৪ ঘণ্টায় পেয়েছি। Droplomart এর সার্ভিস বেস্ট!",
            date = "2 days ago",
            isVerifiedPurchase = true
        ),
        ProductReview(
            productId = 211,
            userName = "Kazi Mahfuzur Rahman",
            rating = 4.8f,
            comment = "Original Recrsi neckband with crisp sound and extreme battery backup. Highly recommended!",
            date = "5 days ago",
            isVerifiedPurchase = true
        ),
        ProductReview(
            productId = 224,
            userName = "Sheikh Sabbir",
            rating = 5.0f,
            comment = "Hoco W35 Max headphone sound is superb, rich deep bass and comfortable ear cushions.",
            date = "1 week ago",
            isVerifiedPurchase = true
        ),
        ProductReview(
            productId = 220,
            userName = "Nusrat Jahan (Chattogram)",
            rating = 5.0f,
            comment = "লাক্সাসফিট স্মার্ট ওয়াচ দেখতে খুব প্রিমিয়াম এবং কলিং ফিচার নিখুঁত কাজ করে। প্যাকেজিং খুব চমৎকার ছিল।",
            date = "3 days ago",
            isVerifiedPurchase = true
        )
    )

    val initialQAs = listOf(
        ProductQA(
            productId = 209,
            question = "Is this Joyroom power bank original with warranty barcode?",
            answer = "Yes! 100% authentic Joyroom power bank with official warranty barcode.",
            askedBy = "Imran Khan",
            answeredBy = "Droplomart Verified Support",
            date = "Yesterday"
        ),
        ProductQA(
            productId = 220,
            question = "সিম কার্ড লাগিয়ে সরাসরি কথা বলা যায়?",
            answer = "হ্যাঁ, এতে 4G/2G সিম সাপোর্ট করে এবং সরাসরি কলিং ও মেসেজিং করা যায়।",
            askedBy = "Rakib Hassan",
            answeredBy = "Droplomart Customer Care",
            date = "4 days ago"
        ),
        ProductQA(
            productId = 214,
            question = "মেশিনে মশলা ও কফি সহজে গুঁড়া করা যাবে?",
            answer = "হ্যাঁ, শক্তিশালী স্টেইনলেস স্টিল ব্লেডের সাহায্যে ১০-১৫ সেকেন্ডে যে কোনো মশলা বা কফি গুঁড়া হয়ে যায়।",
            askedBy = "Faruk Mia (Sylhet)",
            answeredBy = "Droplomart Verification Team",
            date = "1 week ago"
        )
    )

    val sampleOrders: List<Order> = emptyList()
}
