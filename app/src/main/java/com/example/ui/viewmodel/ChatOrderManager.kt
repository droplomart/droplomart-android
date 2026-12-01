package com.example.ui.viewmodel

import com.example.data.model.DeliveryZone
import com.example.data.model.Product
import com.example.data.model.UserProfile

data class ChatOrderDraft(
    val product: Product? = null,
    val quantity: Int = 1,
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val city: String = "Dhaka",
    val deliveryZone: DeliveryZone = DeliveryZone.INSIDE_DHAKA,
    val candidateProducts: List<Product> = emptyList()
)

enum class ChatOrderFlowState {
    NONE,
    SELECTING_PRODUCT,
    ASKING_QUANTITY,
    ASKING_NAME,
    ASKING_PHONE,
    ASKING_ADDRESS,
    CONFIRMING_ORDER,
    AWAITING_OTP,
    SUBMITTING_ORDER,
    ORDER_FAILED
}

data class ChatOrderStepResult(
    val botResponse: String? = null,
    val newFlowState: ChatOrderFlowState,
    val newDraft: ChatOrderDraft,
    val newSuggestedReplies: List<String> = emptyList(),
    val shouldPassToBackendAssistant: Boolean = false,
    val shouldSendOtp: Boolean = false,
    val otpPhoneToSend: String? = null,
    val otpCodeToVerify: String? = null
)

object ChatOrderManager {

    fun toBanglaDigits(number: Any): String {
        return number.toString().map { char ->
            when (char) {
                '0' -> '০'
                '1' -> '১'
                '2' -> '২'
                '3' -> '৩'
                '4' -> '৪'
                '5' -> '৫'
                '6' -> '৬'
                '7' -> '৭'
                '8' -> '৮'
                '9' -> '৯'
                else -> char
            }
        }.joinToString("")
    }

    fun normalizeBanglaDigitsToEnglish(input: String): String {
        return input.map { char ->
            when (char) {
                '০' -> '0'
                '১' -> '1'
                '২' -> '2'
                '৩' -> '3'
                '৪' -> '4'
                '৫' -> '5'
                '৬' -> '6'
                '৭' -> '7'
                '৮' -> '8'
                '৯' -> '9'
                else -> char
            }
        }.joinToString("")
    }

    fun isOrderIntent(text: String): Boolean {
        val lower = text.lowercase().trim()
        val orderKeywords = listOf(
            "অর্ডার", "order", "কিনতে", "কিনব", "কিনবো", "buy", "purchase",
            "নিতে চাই", "নিব", "নেব", "বুকিং", "book", "পাঠান", "পাঠিয়ে দিন",
            "দোকান", "ডেলিভারি দিন", "ক্রয়"
        )
        return orderKeywords.any { lower.contains(it) }
    }

    fun isCancelIntent(text: String): Boolean {
        val lower = text.lowercase().trim()
        val cancelKeywords = listOf(
            "বাতিল", "বাতিল করুন", "cancel", "চাই না", "দরকার নেই", "বাদ", "বাদ দিন", "stop", "না", "no"
        )
        return cancelKeywords.any { lower == it || lower.contains("বাতিল") || lower.contains("cancel") || lower == "চাই না" || lower == "দরকার নেই" || lower == "বাদ দিন" }
    }

    fun isConfirmIntent(text: String): Boolean {
        val lower = text.lowercase().trim()
        val confirmKeywords = listOf(
            "হ্যাঁ", "yes", "confirm", "কনফার্ম", "হাঁ", "জি", "ok", "ঠিক আছে",
            "করব", "অর্ডার কনফার্ম", "অর্ডার দিন", "পাঠিয়ে দিন", "sure", "done", "yes please"
        )
        return confirmKeywords.any { lower.contains(it) || lower == "yes" || lower == "y" || lower == "হ্যাঁ" }
    }

    fun isStartNewOrderIntent(text: String): Boolean {
        val lower = text.lowercase().trim()
        val startKeywords = listOf(
            "🛒 প্রোডাক্ট অর্ডার করতে চাই",
            "প্রোডাক্ট অর্ডার করতে চাই",
            "নতুন অর্ডার",
            "নতুন অর্ডার করতে চাই",
            "নতুন পণ্য অর্ডার",
            "🛒 নতুন পণ্য অর্ডার",
            "অন্য পণ্য অর্ডার",
            "নতুন প্রোডাক্ট অর্ডার",
            "নতুন করে অর্ডার করতে চাই"
        )
        return startKeywords.any { lower == it.lowercase() || lower.contains(it.lowercase()) }
    }

    fun isContinueOrderIntent(text: String): Boolean {
        val lower = text.lowercase().trim()
        val continueWords = listOf(
            "অর্ডার চালিয়ে যান",
            "চালিয়ে যান",
            "চালিয়ে যাও",
            "চালিয়ে যান",
            "অর্ডার চালিয়ে যান",
            "continue",
            "continue order"
        )
        return continueWords.any { lower.contains(it) }
    }

    fun isPredefinedQuickInquiry(text: String): Boolean {
        val clean = text.trim()
        val quickPhrases = listOf(
            "🛒 প্রোডাক্ট অর্ডার করতে চাই",
            "প্রোডাক্ট অর্ডার করতে চাই",
            "ডেলিভারি চার্জ কত?",
            "ডেলিভারি চার্জ কত",
            "ডেলিভারী চার্জ কত?",
            "ডেলিভারী চার্জ কত",
            "bKash পেমেন্ট কিভাবে করবো?",
            "bKash পেমেন্ট কিভাবে করব?",
            "bkash পেমেন্ট কিভাবে করবো?",
            "bkash পেমেন্ট কিভাবে করব?",
            "বিকাশ পেমেন্ট কিভাবে করবো?",
            "বিকাশ পেমেন্ট কিভাবে করব?",
            "পণ্য পরিবর্তন বা রিটার্ন কিভাবে করবো?",
            "পণ্য পরিবর্তন বা রিটার্ন কিভাবে করব?",
            "অর্ডার ট্র্যাকিং কিভাবে দেখবো?",
            "অর্ডার ট্র্যাকিং কিভাবে দেখব?",
            "পণ্যের বিবরণ ও দাম কত?",
            "পণ্যের বিবরণ ও দাম কত",
            "🛒 এই পণ্যটি অর্ডার করতে চাই"
        )
        return quickPhrases.any { clean.equals(it, ignoreCase = true) }
    }

    fun isQuestionOrInquiry(text: String): Boolean {
        val lower = text.lowercase().trim()
        if (lower.contains("?") || lower.contains("？")) return true
        val qWords = listOf(
            "কত", "কবে", "কখন", "কোথায়", "কোথায়", "কিভাবে", "কীভাবে", "কেন",
            "হবে কি", "যাবে কি", "পাব কি", "আছে কি", "দিবেন কি", "পাওয়া যায়", "পাওয়া যাবে",
            "হোম ডেলিভারি", "কুরিয়ার", "ডেলিভারি", "পেমেন্ট", "বিকাশ", "bkash",
            "how", "when", "where", "what", "which", "why", "who"
        )
        return qWords.any { lower.contains(it) }
    }

    fun isDeliveryChargeInquiry(text: String): Boolean {
        val lower = text.lowercase().trim()
        val exactOrSpecific = listOf(
            "ডেলিভারি চার্জ কত?", "ডেলিভারি চার্জ কত", "ডেলিভারী চার্জ কত?", "ডেলিভারী চার্জ কত",
            "ডেলিভারি চার্জ", "ডেলিভারী চার্জ", "ডেলিভারি খরচ", "শিপিং চার্জ", "শিপিং খরচ",
            "ডেলিভারি ফি", "ডেলিভারি কত", "ডেলিভারির খরচ", "delivery charge", "delivery fee",
            "shipping charge", "shipping fee", "shipping cost", "delivery cost",
            "কবে পাবো", "কবে পাব", "কখন পাব", "কত দিন লাগবে", "কত দিনে ডেলিভারি", "ডেলিভারি সময়", "delivery time",
            "হোম ডেলিভারি", "কুরিয়ার চার্জ", "কুরিয়ার ফি", "steadfast", "কুরিয়ার খরচ"
        )
        if (exactOrSpecific.any { lower.contains(it) || lower == it }) return true
        val hasDelivery = lower.contains("ডেলিভারি") || lower.contains("ডেলিভারী") || lower.contains("delivery") || lower.contains("শিপিং") || lower.contains("shipping") || lower.contains("কুরিয়ার")
        val hasCostOrTime = lower.contains("চার্জ") || lower.contains("খরচ") || lower.contains("ফি") || lower.contains("কত") || lower.contains("সময়") || lower.contains("cost") || lower.contains("fee") || lower.contains("time") || lower.contains("কবে") || lower.contains("কখন")
        return hasDelivery && (hasCostOrTime || lower.contains("হোম ডেলিভারি"))
    }

    fun isPaymentMethodInquiry(text: String): Boolean {
        val lower = text.lowercase().trim()
        val exactOrSpecific = listOf(
            "bkash পেমেন্ট কিভাবে করবো?", "bkash পেমেন্ট কিভাবে করব?",
            "বিকাশ পেমেন্ট কিভাবে করবো?", "বিকাশ পেমেন্ট কিভাবে করব?",
            "bkash পেমেন্ট কিভাবে করবো", "bkash পেমেন্ট কিভাবে করব",
            "বিকাশ পেমেন্ট", "bkash payment", "পেমেন্ট মেথড", "payment method",
            "ক্যাশ অন ডেলিভারি কি আছে", "অগ্রিম টাকা দেওয়া লাগবে"
        )
        if (exactOrSpecific.any { lower.contains(it) }) return true
        val hasPayment = lower.contains("bkash") || lower.contains("বিকাশ") || lower.contains("নগদ") || lower.contains("nagad") || lower.contains("rocket") || lower.contains("রকেট") || lower.contains("পেমেন্ট") || lower.contains("payment")
        val hasHowOrMethod = lower.contains("কিভাবে") || lower.contains("করব") || lower.contains("করবো") || lower.contains("পদ্ধতি") || lower.contains("মেথড") || lower.contains("how") || lower.contains("method") || lower.contains("number") || lower.contains("নম্বর") || lower.contains("দেওয়া")
        return hasPayment && (hasHowOrMethod || lower.contains("পেমেন্ট") || lower.contains("payment"))
    }

    fun isReturnWarrantyInquiry(text: String): Boolean {
        val lower = text.lowercase().trim()
        val keywords = listOf(
            "পণ্য পরিবর্তন বা রিটার্ন কিভাবে করবো?", "পণ্য পরিবর্তন বা রিটার্ন কিভাবে করব?",
            "রিটার্ন", "return", "পরিবর্তন", "change", "রিপ্লেসমেন্ট", "replacement",
            "ওয়ারেন্টি", "ওয়ারেন্টি", "warranty", "গ্যারান্টি", "guarantee",
            "ফেরত", "refund", "নষ্ট হলে", "খারাপ হলে", "ভাঙা", "ড্যামেজ", "damage"
        )
        return keywords.any { lower.contains(it) }
    }

    fun isOrderTrackingInquiry(text: String): Boolean {
        val lower = text.lowercase().trim()
        val keywords = listOf(
            "অর্ডার ট্র্যাকিং কিভাবে দেখবো?", "অর্ডার ট্র্যাকিং কিভাবে দেখব?",
            "অর্ডার ট্র্যাকিং", "ট্র্যাকিং", "ট্র্যাক", "tracking", "track", "আমার অর্ডার কোথায়", "অর্ডার স্ট্যাটাস", "order status"
        )
        return keywords.any { lower.contains(it) }
    }

    fun isContactSupportInquiry(text: String): Boolean {
        val lower = text.lowercase().trim()
        val keywords = listOf(
            "কাস্টমার কেয়ার", "কাস্টমার কেয়ার", "হেল্পলাইন", "যোগাযোগ", "helpline",
            "customer care", "whatsapp", "হোয়াটসঅ্যাপ", "হোয়াটসঅ্যাপ",
            "ফোন নম্বর", "নাম্বার", "কথা বলতে চাই", "সাহায্য চাই", "help"
        )
        return keywords.any { lower.contains(it) }
    }

    fun isProductDetailsInquiry(text: String): Boolean {
        val lower = text.lowercase().trim()
        val keywords = listOf(
            "পণ্যের বিবরণ ও দাম কত?", "পণ্যের বিবরণ ও দাম কত", "পণ্যের বিবরণ", "বিবরণ ও দাম",
            "দাম কত?", "দাম কত", "মূল্য কত", "price koto", "rate koto", "বিবরণ দিন", "স্পেসিফিকেশন"
        )
        return keywords.any { lower.contains(it) }
    }

    fun isGreeting(text: String): Boolean {
        val lower = text.lowercase().trim()
        val greetings = listOf(
            "হ্যালো", "হাই", "hello", "hi", "hey", "সালাম", "assalamu alaikum", "আসসালামু আলাইকুম", "কেমন আছেন"
        )
        return greetings.any { lower == it || lower.startsWith(it) }
    }

    data class GeneralInquiryResult(
        val response: String,
        val suggestedReplies: List<String>
    )

    fun detectGeneralInquiry(rawMessage: String, currentProduct: Product? = null): GeneralInquiryResult? {
        val trimmed = rawMessage.trim()

        // 1. Delivery Charge / Shipping / Timeline
        if (isDeliveryChargeInquiry(trimmed)) {
            val response = buildString {
                appendLine("🚚 **Droplomart ডেলিভারি চার্জ ও সময়সূচী:**")
                appendLine()
                appendLine("• **ঢাকা সিটির ভেতর:** ৳৭০ (২৪ থেকে ৪৮ ঘণ্টার মধ্যে নিশ্চিত হোম ডেলিভারি)")
                appendLine("• **ঢাকা সিটির বাইরে (সারা বাংলাদেশ):** ৳১৩০ (২ থেকে ৩ দিনের মধ্যে হোম ডেলিভারি)")
                appendLine()
                appendLine("✅ **ক্যাশ অন ডেলিভারি (COD):** সারা বাংলাদেশেই পণ্য হাতে পেয়ে চেক করে মূল্য পরিশোধের সুবিধা রয়েছে।")
                appendLine("📦 **কুরিয়ার পার্টনার:** Steadfast Courier এর মাধ্যমে প্রতিটি পার্সেল দ্রুত ও নিরাপদে পাঠানো হয়।")
            }
            return GeneralInquiryResult(
                response = response.trim(),
                suggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "bKash পেমেন্ট কিভাবে করবো?", "রিটার্ন পলিসি কি?", "কাস্টমার সাপোর্ট")
            )
        }

        // 2. Payment methods / bKash / Nagad / COD
        if (isPaymentMethodInquiry(trimmed)) {
            val response = buildString {
                appendLine("💳 **Droplomart পেমেন্ট পদ্ধতি:**")
                appendLine()
                appendLine("১. **ক্যাশ অন ডেলিভারি (Cash on Delivery):**")
                appendLine("অর্ডারের সময় কোনো অগ্রিম টাকা পরিশোধ করতে হয় না। পার্সেল ডেলিভারি পাওয়ার পর ডেলিভারি ম্যানের কাছে মূল্য পরিশোধ করবেন।")
                appendLine()
                appendLine("২. **bKash / Nagad / Rocket পেমেন্ট:**")
                appendLine("ডেলিভারি ম্যানের কাছে পার্সেল গ্রহণের সময়ও bKash/Nagad করতে পারেন অথবা অর্ডারের পর আমাদের অফিশিয়াল বিকাশ নম্বরে পে করতে পারেন।")
                appendLine()
                appendLine("🔒 কোনো গোপন চার্জ নেই, ১০০% নিরাপদ শপিং!")
            }
            return GeneralInquiryResult(
                response = response.trim(),
                suggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "রিটার্ন পলিসি কি?", "কাস্টমার সাপোর্ট")
            )
        }

        // 3. Return / Replacement / Warranty Policy
        if (isReturnWarrantyInquiry(trimmed)) {
            val response = buildString {
                appendLine("🛡️ **৭ দিনের রিপ্লেসমেন্ট ওয়ারেন্টি ও রিটার্ন পলিসি:**")
                appendLine()
                appendLine("• ড্রপ্লোমার্ট-এর প্রতিটি পণ্যে পাচ্ছেন **৭ দিনের ফ্রি রিপ্লেসমেন্ট গ্যারান্টি**!")
                appendLine("• পণ্যে কোনো সমস্যা, ত্রুটি বা ভাঙা থাকলে ডেলিভারি পাওয়ার ৭ দিনের মধ্যে আমাদের WhatsApp বা হেল্পলাইনে জানালে বিনামূল্যে পণ্য পরিবর্তন বা রিটার্ন করে দেওয়া হবে।")
                appendLine("• পার্সেল খোলার সময় একটি ছোট আনবক্সিং ভিডিও করে রাখার অনুরোধ করা হচ্ছে।")
            }
            return GeneralInquiryResult(
                response = response.trim(),
                suggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "bKash পেমেন্ট কিভাবে করবো?", "সাহায্য চাই")
            )
        }

        // 4. Order Tracking
        if (isOrderTrackingInquiry(trimmed)) {
            val response = buildString {
                appendLine("📍 **অর্ডার ট্র্যাকিং করার সহজ নিয়ম:**")
                appendLine()
                appendLine("১. ড্রপ্লোমার্ট অ্যাপের নিচের মেনু থেকে **Orders** ট্যাবে যান।")
                appendLine("২. সেখানে আপনার সমস্ত সাম্প্রতিক অর্ডারের লাইভ স্ট্যাটাস দেখতে পাবেন।")
                appendLine("৩. পার্সেল কুরিয়ারে হস্তান্তর করা হলে Steadfast এর ট্র্যাকিং কোড ও ট্র্যাকিং লিংকের মাধ্যমে সরাসরি লোকেশন ট্র্যাক করতে পারবেন।")
            }
            return GeneralInquiryResult(
                response = response.trim(),
                suggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "কাস্টমার সাপোর্ট")
            )
        }

        // 5. Customer Care / Helpline / Contact
        if (isContactSupportInquiry(trimmed)) {
            val response = buildString {
                appendLine("📞 **Droplomart হেল্পলাইন ও কাস্টমার সাপোর্ট:**")
                appendLine()
                appendLine("• **হটলাইন / মোবাইল:** 01700-000000 (সকাল ৯:০০টা - রাত ১০:০০টা)")
                appendLine("• **WhatsApp সাপোর্ট:** 01700-000000 (মেসেজের মাধ্যমে তাৎক্ষণিক সহায়তা)")
                appendLine("• **ইমেইল:** support@droplomart.com")
                appendLine("• **অফিস:** হাউজ #১২, রোড #০৫, ধানমন্ডি, ঢাকা-১২০৫।")
                appendLine()
                appendLine("যেকোনো প্রশ্ন বা সমস্যায় আমরা সর্বদা আপনার পাশে আছি! ❤️")
            }
            return GeneralInquiryResult(
                response = response.trim(),
                suggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "bKash পেমেন্ট কিভাবে করবো?")
            )
        }

        // 6. Product Details & Price Inquiry
        if (isProductDetailsInquiry(trimmed)) {
            val response = if (currentProduct != null) {
                buildString {
                    appendLine("📦 **${currentProduct.title}**")
                    appendLine("• অফার মূল্য: **৳${currentProduct.discountPrice.toInt()}** (মূল মূল্য: ৳${currentProduct.basePrice.toInt()})")
                    appendLine("• ক্যাটাগরি: ${currentProduct.category}")
                    appendLine("• বিবরণ: ${currentProduct.description}")
                    appendLine("• স্টক: ${if (currentProduct.stockCount > 0) "ইন-স্টক (${currentProduct.stockCount} টি)" else "স্টক শেষ"}")
                    appendLine("• ওয়ারেন্টি: ${currentProduct.warranty}")
                    appendLine()
                    appendLine("👉 আপনি কি এই পণ্যটি অর্ডার করতে চান? 'হ্যাঁ, অর্ডার করতে চাই' অথবা '১ পিস' লিখে জানান।")
                }
            } else {
                "আপনি কোন পণ্যটির দাম বা বিবরণ জানতে চান? অনুগ্রহ করে পণ্যের নাম বা মডেলটি লিখে জানান (যেমন: তেল স্প্রেয়ার, পাওয়ার ব্যাংক, গ্রাইন্ডার, ইত্যাদি)।"
            }
            return GeneralInquiryResult(
                response = response.trim(),
                suggestedReplies = if (currentProduct != null) listOf("🛒 এই পণ্যটি অর্ডার করতে চাই", "১ পিস", "ডেলিভারি চার্জ কত?", "বাতিল করুন")
                else listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "bKash পেমেন্ট কিভাবে করবো?")
            )
        }

        // 7. Greeting / Salutation
        if (isGreeting(trimmed)) {
            val response = buildString {
                appendLine("👋 হ্যালো! Droplomart AI কাস্টমার সাপোর্টে আপনাকে স্বাগতম।")
                appendLine()
                appendLine("আমি আপনাকে যেকোনো পণ্য খুঁজে দিতে, সরাসরি অর্ডার করতে, অথবা ডেলিভারি চার্জ ও পেমেন্ট সংক্রান্ত তথ্য দিতে পারি। আজ আপনাকে কিভাবে সহায়তা করতে পারি?")
            }
            return GeneralInquiryResult(
                response = response.trim(),
                suggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "bKash পেমেন্ট কিভাবে করবো?", "অর্ডার ট্র্যাকিং")
            )
        }

        return null
    }

    fun looksLikeCustomerName(text: String): Boolean {
        val clean = text.removePrefix("নাম").removePrefix(":").removePrefix("আমার নাম").trim()
        if (clean.length < 2 || clean.length > 50) return false
        val forbidden = listOf(
            "?", "কত", "চার্জ", "পেমেন্ট", "বিকাশ", "bkash", "ডেলিভারি", "অর্ডার", "দাম", "টাকা",
            "কবে", "কিভাবে", "রিটার্ন", "ওয়ারেন্টি", "ওয়ারেন্টি", "ট্র্যাকিং", "track", "cancel", "বাতিল",
            "help", "হেল্প", "সাহায্য", "পণ্য", "প্রোডাক্ট"
        )
        if (forbidden.any { clean.lowercase().contains(it) }) return false
        if (extractPhone(clean) != null) return false
        if (clean.all { it.isDigit() || it.isWhitespace() || it == '-' || it == '+' }) return false
        return true
    }

    fun extractQuantity(text: String): Int? {
        val normalized = normalizeBanglaDigitsToEnglish(text)
        val regexWithUnit = Regex("""\b(\d+)\s*(?:টা|টি|পিস|pcs|pc|piece|pieces|qty)\b""", RegexOption.IGNORE_CASE)
        val match = regexWithUnit.find(normalized)
        if (match != null) {
            val q = match.groupValues[1].toIntOrNull()
            if (q != null && q in 1..50) return q
        }
        val bengaliWords = mapOf(
            "এক" to 1, "দুই" to 2, "তিন" to 3, "চার" to 4, "পাঁচ" to 5
        )
        for ((word, num) in bengaliWords) {
            if (text.contains(word) && (text.contains("পিস") || text.contains("টা") || text.contains("টি"))) {
                return num
            }
        }
        val pureNum = normalized.trim().toIntOrNull()
        if (pureNum != null && pureNum in 1..50) return pureNum
        return null
    }

    fun extractPhone(text: String): String? {
        val normalized = normalizeBanglaDigitsToEnglish(text)
        val regex = Regex("""(?:\+?88)?(01[3-9]\d{8})\b""")
        val match = regex.find(normalized)
        return match?.groupValues?.get(1)
    }

    fun extractOtpCode(text: String): String? {
        val normalized = normalizeBanglaDigitsToEnglish(text)
        // 1. Boundary-checked 6 consecutive digits (e.g. "123456" or inside a sentence "কোড 123456")
        val regex = Regex("""\b\d{6}\b""")
        val match = regex.find(normalized)
        if (match != null) {
            return match.value
        }
        // 2. 3-3 hyphenated or space format (e.g. "123-456" or "123 456")
        val splitRegex = Regex("""\b(\d{3})[- ](\d{3})\b""")
        val splitMatch = splitRegex.find(normalized)
        if (splitMatch != null) {
            return splitMatch.groupValues[1] + splitMatch.groupValues[2]
        }
        // 3. Isolated digits if total count is exactly 6 and not a phone number
        val digitsOnly = normalized.filter { it.isDigit() }
        if (digitsOnly.length == 6) {
            return digitsOnly
        }
        return null
    }

    fun isResendOtpIntent(text: String): Boolean {
        val lower = text.lowercase().trim()
        val keywords = listOf(
            "আবার পাঠান", "resend", "পুনরায় পাঠান", "পুনরায় otp", "আবার otp",
            "কোড আসেনি", "কোড পাইনি", "otp পাইনি", "নতুন otp", "নতুন কোড",
            "আবার কোড", "resend otp", "send again", "আবার ওটিপি", "otp আবার পাঠান"
        )
        return keywords.any { lower.contains(it) }
    }

    fun determineDeliveryZone(address: String): DeliveryZone {
        val lower = address.lowercase()
        val insideDhakaKeywords = listOf(
            "ঢাকা", "dhaka", "ধানমন্ডি", "dhanmondi", "মিরপুর", "mirpur",
            "গুলশান", "gulshan", "বনানী", "banani", "উত্তরা", "uttara",
            "মোহাম্মদপুর", "mohammadpur", "মতিঝিল", "motijheel", "বাড্ডা", "badda",
            "খিলগাঁও", "khilgaon", "বাসাবো", "মগবাজার", "তেজগাঁও", "ফার্মগেট",
            "যাত্রাবাড়ী", "যাত্রাবাড়ি", "jatrabari", "পুরান ঢাকা", "পুরানো ঢাকা",
            "শ্যামলী", "কাকরাইল", "পল্টন", "মালিবাগ", "শান্তিনগর", "লালবাগ", "রামপুরা"
        )

        return when {
            insideDhakaKeywords.any { lower.contains(it) } -> DeliveryZone.INSIDE_DHAKA
            else -> DeliveryZone.OUTSIDE_DHAKA
        }
    }

    private val synonymMap = mapOf(
        "oil" to listOf("তেল", "অয়েল", "অয়েল"),
        "তেল" to listOf("oil", "অয়েল", "অয়েল"),
        "অয়েল" to listOf("oil", "তেল"),
        "অয়েল" to listOf("oil", "তেল"),
        "sprayer" to listOf("স্প্রেয়ার", "স্প্রে", "spray", "dispenser"),
        "spray" to listOf("স্প্রে", "স্প্রেয়ার", "sprayer"),
        "স্প্রেয়ার" to listOf("sprayer", "spray", "স্প্রে"),
        "স্প্রে" to listOf("spray", "sprayer", "স্প্রেয়ার"),
        "keyboard" to listOf("কীবোর্ড", "keyboard"),
        "কীবোর্ড" to listOf("keyboard"),
        "mouse" to listOf("মাউস", "mouse"),
        "মাউস" to listOf("mouse"),
        "watch" to listOf("স্মার্ট", "ওয়াচ", "ওয়াচ", "ঘড়ি", "ঘড়ি", "smartwatch"),
        "ওয়াচ" to listOf("watch", "smart", "ঘড়ি", "ঘড়ি"),
        "ওয়াচ" to listOf("watch", "smart", "ঘড়ি", "ঘড়ি"),
        "ঘড়ি" to listOf("watch", "smart"),
        "ঘড়ি" to listOf("watch", "smart"),
        "headphone" to listOf("হেডফোন", "earphone", "hoco"),
        "হেডফোন" to listOf("headphone", "earphone"),
        "neckband" to listOf("নেকব্যান্ড", "recrsi", "bluetooth"),
        "নেকব্যান্ড" to listOf("neckband", "recrsi"),
        "power" to listOf("পাওয়ার", "পাওয়ার", "powerbank"),
        "powerbank" to listOf("পাওয়ার", "পাওয়ার", "joyroom", "power bank"),
        "পাওয়ার" to listOf("power", "powerbank"),
        "পাওয়ার" to listOf("power", "powerbank"),
        "speaker" to listOf("স্পিকার", "sound", "bluetooth"),
        "স্পিকার" to listOf("speaker", "sound"),
        "trimmer" to listOf("ট্রিমার", "শেভার", "htc"),
        "ট্রিমার" to listOf("trimmer", "htc"),
        "chopper" to listOf("চপার", "কাটার", "chopper"),
        "চপার" to listOf("chopper"),
        "grinding" to listOf("গ্রাইন্ডিং", "গ্রাইন্ডার", "grinder"),
        "গ্রাইন্ডিং" to listOf("grinding", "grinder"),
        "hanger" to listOf("হ্যাঙ্গার", "হুক", "hanger"),
        "হ্যাঙ্গার" to listOf("hanger"),
        "brush" to listOf("ব্রাশ", "cleansing", "brush"),
        "ব্রাশ" to listOf("brush")
    )

    fun extractSearchQuery(userMessage: String): String {
        val normalized = normalizeBanglaDigitsToEnglish(userMessage).lowercase()

        val stopWords = setOf(
            "আমি", "আমরা", "একটি", "একটা", "দুইটা", "তিনটা", "চারটা", "পাঁচটা",
            "১টি", "২টি", "৩টি", "৪টি", "৫টি", "১টা", "২টা", "৩টা", "৪টা", "৫টা",
            "পিস", "pcs", "pc", "piece", "pieces", "qty",
            "অর্ডার", "করতে", "চাই", "করব", "করবো", "দেন", "দাও", "দিন", "দেওয়া", "যাবে",
            "কিনতে", "কিনব", "কিনবো", "ক্রয়", "ক্রয়", "নিতে", "নিব", "নেব", "নেবো",
            "পাঠান", "পাঠিয়ে", "পাঠাইয়া", "ডেলিভারি", "delivery", "বুকিং", "book",
            "প্লিজ", "দয়া", "দয়া করে", "করে", "এই", "পণ্যটি", "প্রোডাক্টটি", "প্রোডাক্ট", "আইটেমটি", "আইটেম",
            "order", "buy", "purchase", "want", "please", "send", "i", "need", "to", "the", "a", "an",
            "দাম", "কত", "রেট", "মূল্য", "টাকা", "price", "rate", "cost", "details", "বিবরণ", "আছে", "available",
            "চার্জ", "charge", "পেমেন্ট", "payment", "কিভাবে", "বিকাশ", "bkash", "নগদ", "nagad",
            "রকেট", "rocket", "রিটার্ন", "return", "পরিবর্তন", "রিপ্লেসমেন্ট", "replacement",
            "ওয়ারেন্টি", "ওয়ারেন্টি", "warranty", "ট্র্যাকিং", "tracking", "ট্র্যাক", "হেল্পলাইন",
            "helpline", "কাস্টমার", "সাপোর্ট", "support", "ভাই", "কবে", "পাবো", "পাব"
        )

        // Remove explicit numeric quantities (like "2 pcs", "১টি") from the search query
        val cleanNoQty = normalized.replace(Regex("""\b\d+\s*(?:টা|টি|পিস|pcs|pc|piece|pieces|qty)\b""", RegexOption.IGNORE_CASE), " ")

        // Include \p{M} (combining marks / vowel signs / hasanta) so Bengali text is not broken into isolated consonants
        val tokens = cleanNoQty
            .replace(Regex("""[^\p{L}\p{M}\p{N}\s]"""), " ")
            .split(Regex("""\s+"""))
            .filter { it.isNotBlank() && !stopWords.contains(it) && it.toIntOrNull() == null }

        return tokens.joinToString(" ").trim()
    }

    private data class ScoredCandidate(
        val product: Product,
        val score: Int,
        val isExactTitleMatch: Boolean,
        val matchedTokenRatio: Float
    )

    sealed class ProductSearchResult {
        data class SingleMatch(val product: Product, val score: Int) : ProductSearchResult()
        data class MultipleMatches(val candidates: List<Product>) : ProductSearchResult()
        data class NoMatch(val userQuery: String, val suggestedFuzzy: List<Product> = emptyList()) : ProductSearchResult()
        object EmptyQuery : ProductSearchResult()
    }

    fun searchProductInCatalog(userQuery: String, allProducts: List<Product>): ProductSearchResult {
        if (userQuery.isBlank()) return ProductSearchResult.EmptyQuery

        val queryTokens = userQuery.lowercase().split(Regex("""\s+""")).filter { it.isNotBlank() }
        if (queryTokens.isEmpty()) return ProductSearchResult.EmptyQuery

        val scored = allProducts.map { product ->
            val titleEn = product.title.lowercase()
            val titleBn = product.titleBn.lowercase()
            val category = (product.category + " " + product.subCategory).lowercase()
            val brand = product.brand.lowercase()
            val desc = product.description.lowercase()
            val sku = product.sku.lowercase()
            val fullText = "$titleEn $titleBn $category $brand $desc $sku"

            var score = 0
            var isExactTitleMatch = false

            // 1. Exact phrase match in title or titleBn
            if (titleEn.contains(userQuery) || titleBn.contains(userQuery)) {
                score += 120
                isExactTitleMatch = true
            } else if (brand.contains(userQuery) || category.contains(userQuery)) {
                score += 60
            }

            // 2. Token-level matching with bidirectional Bengali/English synonyms
            var matchedTokensInTitle = 0
            var matchedTokensTotal = 0

            for (token in queryTokens) {
                val synonyms = synonymMap[token] ?: emptyList()
                val searchVariants = listOf(token) + synonyms

                val matchedInTitle = searchVariants.any { titleEn.contains(it) || titleBn.contains(it) }
                val matchedInDescOrCat = !matchedInTitle && searchVariants.any { fullText.contains(it) }

                if (matchedInTitle) {
                    score += 45
                    matchedTokensInTitle++
                    matchedTokensTotal++
                } else if (matchedInDescOrCat) {
                    score += 20
                    matchedTokensTotal++
                }
            }

            // Bonus if all query tokens matched in title
            if (matchedTokensInTitle == queryTokens.size && queryTokens.isNotEmpty()) {
                score += 50
            } else if (matchedTokensTotal == queryTokens.size && queryTokens.isNotEmpty()) {
                score += 30
            }

            val ratio = if (queryTokens.isNotEmpty()) matchedTokensTotal.toFloat() / queryTokens.size else 0f
            ScoredCandidate(product, score, isExactTitleMatch, ratio)
        }

        // Only consider candidates that actually matched at least 50% of the query tokens
        val viableCandidates = scored
            .filter { it.score >= 40 && it.matchedTokenRatio >= 0.5f }
            .sortedByDescending { it.score }

        if (viableCandidates.isEmpty()) {
            // Broad search for partial or related suggestions (score > 0)
            val fuzzy = scored
                .filter { it.score > 0 }
                .sortedByDescending { it.score }
                .take(3)
                .map { it.product }
            return ProductSearchResult.NoMatch(userQuery = userQuery, suggestedFuzzy = fuzzy)
        }

        if (viableCandidates.size == 1) {
            return ProductSearchResult.SingleMatch(viableCandidates.first().product, viableCandidates.first().score)
        }

        // Multiple candidates: check if top candidate has an overwhelmingly decisive lead
        val top = viableCandidates[0]
        val second = viableCandidates[1]

        val isClearSingleWinner = (top.isExactTitleMatch && !second.isExactTitleMatch && (top.score - second.score >= 40)) ||
                (top.score >= 150 && (top.score - second.score >= 60)) ||
                (top.matchedTokenRatio == 1.0f && second.matchedTokenRatio <= 0.5f && (top.score - second.score >= 40))

        return if (isClearSingleWinner) {
            ProductSearchResult.SingleMatch(top.product, top.score)
        } else {
            ProductSearchResult.MultipleMatches(viableCandidates.take(4).map { it.product })
        }
    }

    fun extractOptionIndex(text: String, candidateCount: Int): Int? {
        if (candidateCount <= 0) return null
        val norm = normalizeBanglaDigitsToEnglish(text).trim().lowercase()

        // Match standalone index inputs like "1", "2", "১", "option 1", "১ নং", "১ নম্বর"
        val singleDigitRegex = Regex("""^(?:option\s*|অপশন\s*|নং\s*|নম্বর\s*)?([1-9])(?:\s*(?:নং|নাম্বার|number|st|nd|rd|th|টি|টা|\.))?$""", RegexOption.IGNORE_CASE)
        val match = singleDigitRegex.find(norm)
        if (match != null) {
            val idx = match.groupValues[1].toInt() - 1
            if (idx in 0 until candidateCount) return idx
        }

        // Match suggested reply format like "1. Oil Sprayer..." or "2. Hoco..."
        val pillRegex = Regex("""^[\(\[]?([1-9])[\.\)\]\-]\s*""")
        val pillMatch = pillRegex.find(norm)
        if (pillMatch != null) {
            val idx = pillMatch.groupValues[1].toInt() - 1
            if (idx in 0 until candidateCount) return idx
        }

        // Exact Bengali/English ordinal words
        if ((norm == "প্রথমটা" || norm == "প্রথমটি" || norm == "first" || norm == "1st") && candidateCount >= 1) return 0
        if ((norm == "দ্বিতীয়টা" || norm == "দ্বিতীয়টি" || norm == "second" || norm == "2nd") && candidateCount >= 2) return 1
        if ((norm == "তৃতীয়টা" || norm == "তৃতীয়টি" || norm == "third" || norm == "3rd") && candidateCount >= 3) return 2

        return null
    }

    fun findMatchingProducts(userMessage: String, allProducts: List<Product>): List<Product> {
        val query = extractSearchQuery(userMessage)
        return when (val result = searchProductInCatalog(query, allProducts)) {
            is ProductSearchResult.SingleMatch -> listOf(result.product)
            is ProductSearchResult.MultipleMatches -> result.candidates
            is ProductSearchResult.NoMatch -> result.suggestedFuzzy
            is ProductSearchResult.EmptyQuery -> emptyList()
        }
    }

    private fun handleProductSearchInFlow(
        rawMessage: String,
        searchQuery: String,
        allProducts: List<Product>,
        currentDraft: ChatOrderDraft,
        userProfile: UserProfile
    ): ChatOrderStepResult {
        val searchResult = searchProductInCatalog(searchQuery, allProducts)

        return when (searchResult) {
            is ProductSearchResult.SingleMatch -> {
                // CLEAR SINGLE MATCH: High confidence!
                val targetProduct = searchResult.product
                val qty = extractQuantity(rawMessage) ?: 1
                val hasExplicitQty = extractQuantity(rawMessage) != null
                val draftWithProd = currentDraft.copy(product = targetProduct, quantity = qty, candidateProducts = emptyList())

                if (hasExplicitQty) {
                    val defaultName = userProfile.fullName
                    val response = buildString {
                        appendLine("অবশ্যই! **${targetProduct.title}** - $qty পিস নির্বাচন করা হয়েছে।")
                        appendLine("(পণ্যের মূল্য: ৳${(targetProduct.discountPrice * qty).toInt()})")
                        appendLine()
                        appendLine("ডেলিভারি পাওয়ার জন্য আপনার **সম্পূর্ণ নাম** লিখুন:")
                        if (defaultName.isNotBlank()) {
                            appendLine("(আপনার প্রোফাইল নাম: **$defaultName**)")
                        }
                    }
                    val suggestions = if (defaultName.isNotBlank()) listOf(defaultName, "বাতিল করুন") else listOf("বাতিল করুন")
                    ChatOrderStepResult(
                        botResponse = response.trim(),
                        newFlowState = ChatOrderFlowState.ASKING_NAME,
                        newDraft = draftWithProd,
                        newSuggestedReplies = suggestions
                    )
                } else {
                    val response = "অবশ্যই! আপনি **${targetProduct.title}** (মূল্য: ৳${targetProduct.discountPrice.toInt()}) অর্ডার করতে চাচ্ছেন।\n\nআপনি কত পিস (Quantity) নিতে চান?"
                    ChatOrderStepResult(
                        botResponse = response,
                        newFlowState = ChatOrderFlowState.ASKING_QUANTITY,
                        newDraft = draftWithProd,
                        newSuggestedReplies = listOf("১ পিস", "২ পিস", "৩ পিস", "বাতিল করুন")
                    )
                }
            }

            is ProductSearchResult.MultipleMatches -> {
                // AMBIGUOUS / MULTIPLE CANDIDATES: Ask user to clarify, never guess!
                val candidates = searchResult.candidates
                val response = buildString {
                    appendLine("আমরা আপনার সার্চ অনুযায়ী নিচের পণ্যগুলো খুঁজে পেয়েছি। আপনি কি এগুলোর কোনোটির কথা বলছেন?")
                    appendLine()
                    candidates.forEachIndexed { idx, prod ->
                        appendLine("${toBanglaDigits(idx + 1)}️⃣ ${prod.title} - ৳${prod.discountPrice.toInt()}")
                    }
                    appendLine()
                    appendLine("দয়া করে নম্বর (১, ২ বা ৩) লিখে জানান অথবা নাম স্পষ্ট করুন:")
                }
                val suggestions = candidates.mapIndexed { idx, p -> "${idx + 1}. ${p.title.take(22)}" } + listOf("বাতিল করুন")
                ChatOrderStepResult(
                    botResponse = response.trim(),
                    newFlowState = ChatOrderFlowState.SELECTING_PRODUCT,
                    newDraft = currentDraft.copy(candidateProducts = candidates, product = null),
                    newSuggestedReplies = suggestions
                )
            }

            is ProductSearchResult.NoMatch -> {
                // NO MATCH: Never guess or pick irrelevant product!
                if (searchResult.suggestedFuzzy.isNotEmpty()) {
                    val candidates = searchResult.suggestedFuzzy
                    val response = buildString {
                        appendLine("দুঃখিত, '${searchQuery}' নামে নির্দিষ্ট কোনো পণ্য খুঁজে পাওয়া যায়নি। আপনি কি নিচের কোনো পণ্যের কথা বলছেন?")
                        appendLine()
                        candidates.forEachIndexed { idx, prod ->
                            appendLine("${toBanglaDigits(idx + 1)}️⃣ ${prod.title} - ৳${prod.discountPrice.toInt()}")
                        }
                        appendLine()
                        appendLine("দয়া করে নম্বর লিখুন অথবা সঠিক নাম জানান:")
                    }
                    val suggestions = candidates.mapIndexed { idx, p -> "${idx + 1}. ${p.title.take(22)}" } + listOf("বাতিল করুন")
                    ChatOrderStepResult(
                        botResponse = response.trim(),
                        newFlowState = ChatOrderFlowState.SELECTING_PRODUCT,
                        newDraft = currentDraft.copy(candidateProducts = candidates, product = null),
                        newSuggestedReplies = suggestions
                    )
                } else {
                    val response = "দুঃখিত, '${searchQuery}' দিয়ে আমাদের ক্যাটালগে কোনো পণ্য খুঁজে পাওয়া যায়নি।\n\nঅনুগ্রহ করে পণ্যের সঠিক নাম বা ব্র্যান্ড উল্লেখ করুন (যেমন: 'তেল স্প্রেয়ার', 'হেয়ার ট্রিমার', 'স্মার্ট ওয়াচ', 'পাওয়ার ব্যাংক', 'কীবোর্ড') অথবা আমাদের শপে থাকা পণ্য দেখতে বলুন।"
                    ChatOrderStepResult(
                        botResponse = response,
                        newFlowState = ChatOrderFlowState.SELECTING_PRODUCT,
                        newDraft = currentDraft.copy(candidateProducts = emptyList(), product = null),
                        newSuggestedReplies = listOf("জনপ্রিয় পণ্য দেখুন", "বাতিল করুন")
                    )
                }
            }

            is ProductSearchResult.EmptyQuery -> {
                ChatOrderStepResult(
                    botResponse = "অনুগ্রহ করে আপনি যে পণ্যটি কিনতে চান তার নাম বা মডেল লিখে জানান।",
                    newFlowState = ChatOrderFlowState.SELECTING_PRODUCT,
                    newDraft = currentDraft.copy(product = null),
                    newSuggestedReplies = listOf("বাতিল করুন")
                )
            }
        }
    }

    fun processMessage(
        userMessage: String,
        currentState: ChatOrderFlowState,
        currentDraft: ChatOrderDraft,
        allProducts: List<Product>,
        userProfile: UserProfile,
        activeProductId: Long? = null
    ): ChatOrderStepResult {
        val trimmed = userMessage.trim()
        val activeProd = currentDraft.product ?: allProducts.find { it.id == activeProductId }

        // 1. Immediate Cancel Intent (Universal across all states - clears state completely)
        if (isCancelIntent(trimmed)) {
            return ChatOrderStepResult(
                botResponse = "অর্ডার প্রক্রিয়া বাতিল করা হয়েছে এবং তথ্য মুছে দেওয়া হয়েছে। আপনার অন্য কোনো পণ্য বা বিষয়ে জানার থাকলে নিঃসংকোচে বলুন।",
                newFlowState = ChatOrderFlowState.NONE,
                newDraft = ChatOrderDraft(),
                newSuggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "bKash পেমেন্ট কিভাবে করবো?", "অর্ডার ট্র্যাকিং কিভাবে দেখবো?"),
                shouldPassToBackendAssistant = false
            )
        }

        // 2. Immediate Start New Order Intent (Universal - overrides any ongoing flow)
        if (isStartNewOrderIntent(trimmed)) {
            val popular = allProducts.take(3)
            val response = buildString {
                appendLine("অবশ্যই! আপনি কোন প্রোডাক্টটি অর্ডার করতে চান? দয়া করে পণ্যের নাম বা মডেল লিখে জানান।")
                if (popular.isNotEmpty()) {
                    appendLine()
                    appendLine("জনপ্রিয় কিছু পণ্য:")
                    popular.forEachIndexed { idx, prod ->
                        appendLine("${toBanglaDigits(idx + 1)}️⃣ ${prod.title} - ৳${prod.discountPrice.toInt()}")
                    }
                }
            }
            val suggestions = popular.mapIndexed { idx, p -> "${idx + 1}. ${p.title.take(20)}" } + listOf("বাতিল করুন")
            return ChatOrderStepResult(
                botResponse = response.trim(),
                newFlowState = ChatOrderFlowState.SELECTING_PRODUCT,
                newDraft = ChatOrderDraft(candidateProducts = popular),
                newSuggestedReplies = suggestions
            )
        }

        // 3. General Inquiries (Quick Inquiry buttons & general customer questions)
        val generalInquiry = detectGeneralInquiry(trimmed, activeProd)
        if (generalInquiry != null) {
            val draftProd = currentDraft.product ?: if (trimmed.contains("এই") || trimmed.contains("দাম") || trimmed.contains("পণ্য")) activeProd else null
            val preservedDraft = if (draftProd != null) {
                currentDraft.copy(product = draftProd, candidateProducts = emptyList())
            } else {
                ChatOrderDraft()
            }

            val suggestions = if (draftProd != null) {
                listOf(
                    "🛒 ${draftProd.title.take(18)} অর্ডার করব",
                    "১ পিস",
                    "ডেলিভারি চার্জ কত?",
                    "bKash পেমেন্ট কিভাবে করবো?",
                    "বাতিল করুন"
                )
            } else {
                generalInquiry.suggestedReplies
            }

            return ChatOrderStepResult(
                botResponse = generalInquiry.response,
                newFlowState = ChatOrderFlowState.NONE,
                newDraft = preservedDraft,
                newSuggestedReplies = suggestions,
                shouldPassToBackendAssistant = false
            )
        }

        // 4. Any other questions or customer inquiries (contains '?' or question words)
        // Must NEVER be mistakenly treated as an order step reply (like quantity, name, phone, address)
        if (isQuestionOrInquiry(trimmed)) {
            return ChatOrderStepResult(
                newFlowState = ChatOrderFlowState.NONE,
                newDraft = currentDraft,
                shouldPassToBackendAssistant = true
            )
        }

        // 5. Check if user clicked "অর্ডার চালিয়ে যান" to resume an on-hold flow
        if (isContinueOrderIntent(trimmed) || (currentDraft.product != null && (trimmed == "অর্ডার চালিয়ে যান" || trimmed == "অর্ডার করব" || trimmed == "হ্যাঁ, অর্ডার করতে চাই"))) {
            val prod = currentDraft.product ?: activeProd
            if (prod != null) {
                val qty = currentDraft.quantity.takeIf { it > 0 } ?: 1
                val defaultName = userProfile.fullName
                val response = buildString {
                    appendLine("অবশ্যই! **${prod.title}** - $qty পিস এর অর্ডার চালু করা হচ্ছে।")
                    appendLine()
                    appendLine("ডেলিভারি পাওয়ার জন্য আপনার **সম্পূর্ণ নাম** লিখে জানান:")
                    if (defaultName.isNotBlank()) {
                        appendLine("(আপনার প্রোফাইল নাম: **$defaultName**)")
                    }
                }
                return ChatOrderStepResult(
                    botResponse = response.trim(),
                    newFlowState = ChatOrderFlowState.ASKING_NAME,
                    newDraft = currentDraft.copy(product = prod, quantity = qty),
                    newSuggestedReplies = if (defaultName.isNotBlank()) listOf(defaultName, "বাতিল করুন") else listOf("বাতিল করুন")
                )
            }
        }

        // 6. If user typed an explicit new product name or search query, even while in a state (except if submitting)
        if (currentState != ChatOrderFlowState.NONE && currentState != ChatOrderFlowState.SUBMITTING_ORDER) {
            val query = extractSearchQuery(trimmed)
            val hasExplicitOrderAction = isOrderIntent(trimmed)
            if (query.isNotBlank() && (hasExplicitOrderAction || query.length >= 3)) {
                val candidateResult = searchProductInCatalog(query, allProducts)
                if (candidateResult is ProductSearchResult.SingleMatch || candidateResult is ProductSearchResult.MultipleMatches) {
                    // User is switching to a different product or searching explicitly!
                    return handleProductSearchInFlow(
                        rawMessage = trimmed,
                        searchQuery = query,
                        allProducts = allProducts,
                        currentDraft = ChatOrderDraft(), // Fresh draft for the new product
                        userProfile = userProfile
                    )
                }
            }
        }

        // 7. Handle state transitions
        when (currentState) {
            ChatOrderFlowState.NONE -> {
                val hasOrderIntent = isOrderIntent(trimmed)
                val targetProduct = currentDraft.product ?: allProducts.find { it.id == activeProductId }
                val explicitQty = extractQuantity(trimmed)

                // 1. If user entered a quantity (e.g. "১ পিস", "২ টি") and we have an active/draft product
                if (targetProduct != null && explicitQty != null) {
                    val updatedDraft = currentDraft.copy(product = targetProduct, quantity = explicitQty, candidateProducts = emptyList())
                    val defaultName = userProfile.fullName
                    val response = buildString {
                        appendLine("অবশ্যই! **${targetProduct.title}** - $explicitQty পিস নির্বাচন করা হয়েছে।")
                        appendLine("(পণ্যের মূল্য: ৳${(targetProduct.discountPrice * explicitQty).toInt()})")
                        appendLine()
                        appendLine("ডেলিভারি পাওয়ার জন্য আপনার **সম্পূর্ণ নাম** লিখুন:")
                        if (defaultName.isNotBlank()) {
                            appendLine("(আপনার প্রোফাইল নাম: **$defaultName**)")
                        }
                    }
                    val suggestions = if (defaultName.isNotBlank()) listOf(defaultName, "বাতিল করুন") else listOf("বাতিল করুন")
                    return ChatOrderStepResult(
                        botResponse = response.trim(),
                        newFlowState = ChatOrderFlowState.ASKING_NAME,
                        newDraft = updatedDraft,
                        newSuggestedReplies = suggestions
                    )
                }

                // 2. If user explicitly wants to order the active/draft product (e.g. "এই পণ্যটি অর্ডার করতে চাই", "১টি কীবোর্ড কিনব")
                if (targetProduct != null && (trimmed.contains("এই") || trimmed.contains("এটা") || trimmed.contains("this") || (hasOrderIntent && !trimmed.contains("নতুন")))) {
                    val response = "অবশ্যই! আপনি **${targetProduct.title}** (মূল্য: ৳${targetProduct.discountPrice.toInt()}) অর্ডার করতে চাচ্ছেন।\n\nআপনি কত পিস (Quantity) নিতে চান?"
                    return ChatOrderStepResult(
                        botResponse = response,
                        newFlowState = ChatOrderFlowState.ASKING_QUANTITY,
                        newDraft = currentDraft.copy(product = targetProduct, candidateProducts = emptyList()),
                        newSuggestedReplies = listOf("১ পিস", "২ পিস", "৩ পিস", "বাতিল করুন")
                    )
                }

                // 3. If user entered a product name or search query across the entire catalog
                val query = extractSearchQuery(trimmed)
                if (query.isNotBlank()) {
                    return handleProductSearchInFlow(
                        rawMessage = trimmed,
                        searchQuery = query,
                        allProducts = allProducts,
                        currentDraft = currentDraft,
                        userProfile = userProfile
                    )
                }

                // 4. Generic "I want to order" without naming a product: Ask user to specify name
                if (hasOrderIntent) {
                    val popular = allProducts.take(3)
                    val response = buildString {
                        appendLine("অবশ্যই! আপনি কোন প্রোডাক্টটি অর্ডার করতে চান? দয়া করে সঠিক পণ্যের নাম বা মডেল লিখে জানান।")
                        if (popular.isNotEmpty()) {
                            appendLine()
                            appendLine("জনপ্রিয় কিছু পণ্য:")
                            popular.forEachIndexed { idx, prod ->
                                appendLine("${toBanglaDigits(idx + 1)}️⃣ ${prod.title} - ৳${prod.discountPrice.toInt()}")
                            }
                        }
                    }
                    val suggestions = popular.mapIndexed { idx, p -> "${idx + 1}. ${p.title.take(20)}" } + listOf("বাতিল করুন")
                    return ChatOrderStepResult(
                        botResponse = response.trim(),
                        newFlowState = ChatOrderFlowState.SELECTING_PRODUCT,
                        newDraft = currentDraft.copy(candidateProducts = popular, product = null),
                        newSuggestedReplies = suggestions
                    )
                }

                // 5. If user didn't express order intent and didn't match a product search, pass to general assistant
                return ChatOrderStepResult(
                    newFlowState = ChatOrderFlowState.NONE,
                    newDraft = currentDraft,
                    shouldPassToBackendAssistant = true
                )
            }

            ChatOrderFlowState.SELECTING_PRODUCT -> {
                // First: check if user picked an explicit index from the suggested list
                val pickedIndex = extractOptionIndex(trimmed, currentDraft.candidateProducts.size)

                if (pickedIndex != null && pickedIndex in currentDraft.candidateProducts.indices) {
                    val selected = currentDraft.candidateProducts[pickedIndex]
                    val qty = extractQuantity(trimmed)
                    return if (qty != null) {
                        val draftWithProd = currentDraft.copy(product = selected, quantity = qty)
                        val defaultName = userProfile.fullName
                        val response = "**${selected.title}** ($qty পিস) নির্বাচন করা হয়েছে। (মূল্য: ৳${(selected.discountPrice * qty).toInt()})\n\nডেলিভারির জন্য আপনার **সম্পূর্ণ নাম** লিখুন:"
                        val suggestions = if (defaultName.isNotBlank()) listOf(defaultName, "বাতিল করুন") else listOf("বাতিল করুন")
                        ChatOrderStepResult(
                            botResponse = response,
                            newFlowState = ChatOrderFlowState.ASKING_NAME,
                            newDraft = draftWithProd,
                            newSuggestedReplies = suggestions
                        )
                    } else {
                        val draftWithProd = currentDraft.copy(product = selected, quantity = 1)
                        val response = "আপনি **${selected.title}** (মূল্য: ৳${selected.discountPrice.toInt()}) নির্বাচন করেছেন।\n\nআপনি কত পিস (Quantity) নিতে চান?"
                        ChatOrderStepResult(
                            botResponse = response,
                            newFlowState = ChatOrderFlowState.ASKING_QUANTITY,
                            newDraft = draftWithProd,
                            newSuggestedReplies = listOf("১ পিস", "২ পিস", "৩ পিস", "বাতিল করুন")
                        )
                    }
                }

                // If not an index, the user entered a product name or search query! Search entire catalog
                val query = extractSearchQuery(trimmed)
                if (query.isNotBlank()) {
                    return handleProductSearchInFlow(
                        rawMessage = trimmed,
                        searchQuery = query,
                        allProducts = allProducts,
                        currentDraft = currentDraft,
                        userProfile = userProfile
                    )
                }

                // Empty or unrecognized input
                val response = "দুঃখিত, পণ্যের নামটি নিশ্চিত করা যায়নি। দয়া করে তালিকা থেকে নম্বর লিখুন অথবা পণ্যের সঠিক নাম বা ব্র্যান্ড জানান।"
                val suggestions = currentDraft.candidateProducts.mapIndexed { idx, p -> "${idx + 1}. ${p.title.take(20)}" } + listOf("বাতিল করুন")
                return ChatOrderStepResult(
                    botResponse = response,
                    newFlowState = ChatOrderFlowState.SELECTING_PRODUCT,
                    newDraft = currentDraft,
                    newSuggestedReplies = suggestions
                )
            }

            ChatOrderFlowState.ASKING_QUANTITY -> {
                val qty = extractQuantity(trimmed)
                if (qty == null) {
                    return ChatOrderStepResult(
                        botResponse = "অনুগ্রহ করে আপনি কত পিস নিতে চান তা সংখ্যায় লিখে জানান (যেমন: ১ পিস, ২ পিস, বা ৩) অথবা অর্ডার বাতিল করতে চাইলে 'বাতিল করুন' লিখুন।",
                        newFlowState = ChatOrderFlowState.ASKING_QUANTITY,
                        newDraft = currentDraft,
                        newSuggestedReplies = listOf("১ পিস", "২ পিস", "৩ পিস", "বাতিল করুন")
                    )
                }

                val updatedDraft = currentDraft.copy(quantity = qty)
                val defaultName = userProfile.fullName
                val response = buildString {
                    appendLine("পরিমাণ: $qty পিস নোট করা হয়েছে।")
                    appendLine()
                    appendLine("ডেলিভারি পাওয়ার জন্য আপনার **সম্পূর্ণ নাম** লিখুন:")
                    if (defaultName.isNotBlank()) {
                        appendLine("(আপনার প্রোফাইল নাম: **$defaultName**)")
                    }
                }
                val suggestions = if (defaultName.isNotBlank()) listOf(defaultName, "বাতিল করুন") else listOf("বাতিল করুন")
                return ChatOrderStepResult(
                    botResponse = response.trim(),
                    newFlowState = ChatOrderFlowState.ASKING_NAME,
                    newDraft = updatedDraft,
                    newSuggestedReplies = suggestions
                )
            }

            ChatOrderFlowState.ASKING_NAME -> {
                val name = trimmed.removePrefix("নাম").removePrefix(":").removePrefix("আমার নাম").trim()
                if (!looksLikeCustomerName(name)) {
                    return ChatOrderStepResult(
                        botResponse = "অনুগ্রহ করে আপনার সঠিক নাম লিখুন (যেমন: মোঃ করিম):",
                        newFlowState = ChatOrderFlowState.ASKING_NAME,
                        newDraft = currentDraft,
                        newSuggestedReplies = if (userProfile.fullName.isNotBlank()) listOf(userProfile.fullName, "বাতিল করুন") else listOf("বাতিল করুন")
                    )
                }

                val updatedDraft = currentDraft.copy(customerName = name)
                val defaultPhone = userProfile.phone
                val response = buildString {
                    appendLine("ধন্যবাদ, $name!")
                    appendLine()
                    appendLine("এবার আপনার সক্রিয় **মোবাইল নম্বর** দিন (যেমন: 017XXXXXXXX):")
                    if (defaultPhone.isNotBlank()) {
                        appendLine("(প্রোফাইল নম্বর: **$defaultPhone**)")
                    }
                }
                val suggestions = if (defaultPhone.isNotBlank()) listOf(defaultPhone, "বাতিল করুন") else listOf("বাতিল করুন")
                return ChatOrderStepResult(
                    botResponse = response.trim(),
                    newFlowState = ChatOrderFlowState.ASKING_PHONE,
                    newDraft = updatedDraft,
                    newSuggestedReplies = suggestions
                )
            }

            ChatOrderFlowState.ASKING_PHONE -> {
                val phone = extractPhone(trimmed)
                if (phone == null || phone.length != 11) {
                    return ChatOrderStepResult(
                        botResponse = "⚠️ মোবাইল নম্বরটি সঠিক নয়। অনুগ্রহ করে একটি সঠিক ১১ ডিজিটের নম্বর দিন (যেমন: 01712345678):",
                        newFlowState = ChatOrderFlowState.ASKING_PHONE,
                        newDraft = currentDraft,
                        newSuggestedReplies = if (userProfile.phone.isNotBlank()) listOf(userProfile.phone, "বাতিল করুন") else listOf("বাতিল করুন")
                    )
                }

                val updatedDraft = currentDraft.copy(customerPhone = phone)
                val defaultAddr = userProfile.defaultAddress
                val response = buildString {
                    appendLine("মোবাইল নম্বর ($phone) গ্রহণ করা হয়েছে।")
                    appendLine()
                    appendLine("এবার আপনার **সম্পূর্ণ ডেলিভারি ঠিকানা ও জেলা/শহর** লিখুন (যেমন: বাসা #১২, রোড #৪, সেক্টর #৩, উত্তরা, ঢাকা):")
                    if (defaultAddr.isNotBlank()) {
                        appendLine("(প্রোফাইল ঠিকানা: **$defaultAddr**)")
                    }
                }
                val suggestions = if (defaultAddr.isNotBlank()) listOf(defaultAddr, "ঢাকা", "চট্টগ্রাম", "বাতিল করুন") else listOf("ঢাকা", "গাজীপুর", "চট্টগ্রাম", "বাতিল করুন")
                return ChatOrderStepResult(
                    botResponse = response.trim(),
                    newFlowState = ChatOrderFlowState.ASKING_ADDRESS,
                    newDraft = updatedDraft,
                    newSuggestedReplies = suggestions
                )
            }

            ChatOrderFlowState.ASKING_ADDRESS -> {
                val address = trimmed
                if (address.length < 4 || address.contains("?") || address.contains("কত")) {
                    return ChatOrderStepResult(
                        botResponse = "অনুগ্রহ করে আপনার বিস্তারিত ঠিকানা ও শহরের নাম লিখুন (যেমন: বাসা নম্বর, এলাকা, থানা, জেলা):",
                        newFlowState = ChatOrderFlowState.ASKING_ADDRESS,
                        newDraft = currentDraft,
                        newSuggestedReplies = listOf("ঢাকা", "চট্টগ্রাম", "বাতিল করুন")
                    )
                }

                val zone = determineDeliveryZone(address)
                val city = when (zone) {
                    DeliveryZone.INSIDE_DHAKA -> "Dhaka"
                    DeliveryZone.OUTSIDE_DHAKA -> "Outside Dhaka"
                }

                val product = currentDraft.product
                if (product == null) {
                    return ChatOrderStepResult(
                        botResponse = "অর্ডারের জন্য কোনো পণ্য নির্বাচন করা হয়নি। দয়া করে আপনার পছন্দের পণ্যটির নাম জানান।",
                        newFlowState = ChatOrderFlowState.SELECTING_PRODUCT,
                        newDraft = currentDraft,
                        newSuggestedReplies = listOf("জনপ্রিয় পণ্য দেখুন", "বাতিল করুন")
                    )
                }
                val qty = currentDraft.quantity
                val subtotal = product.discountPrice * qty
                val deliveryCharge = zone.cost
                val total = subtotal + deliveryCharge

                val updatedDraft = currentDraft.copy(
                    deliveryAddress = address,
                    city = city,
                    deliveryZone = zone
                )

                val summary = buildString {
                    appendLine("📋 **আপনার অর্ডারের সম্পূর্ণ বিবরণী:**")
                    appendLine("━━━━━━━━━━━━━━━━━━━")
                    appendLine("📦 **পণ্য:** ${product.title}")
                    appendLine("🔢 **পরিমাণ:** $qty টি")
                    appendLine("💵 **পণ্যের মূল্য:** ৳${subtotal.toInt()}")
                    appendLine("🚚 **ডেলিভারি চার্জ:** ৳${deliveryCharge.toInt()} (${zone.zoneName})")
                    appendLine("💰 **সর্বমোট প্রদেয়: ৳${total.toInt()}** (ক্যাশ অন ডেলিভারি)")
                    appendLine("━━━━━━━━━━━━━━━━━━━")
                    appendLine("👤 **গ্রাহকের তথ্য:**")
                    appendLine("• নাম: ${updatedDraft.customerName}")
                    appendLine("• মোবাইল: ${updatedDraft.customerPhone}")
                    appendLine("• ডেলিভারি ঠিকানা: ${updatedDraft.deliveryAddress}")
                    appendLine("━━━━━━━━━━━━━━━━━━━")
                    appendLine("আপনি কি এই অর্ডারটি কনফার্ম করতে চান?")
                    appendLine("👉 কনফার্ম করতে লিখুন **'হ্যাঁ'** অথবা **'Yes'**।")
                    appendLine("👉 বাতিল করতে লিখুন **'না'** অথবা **'Cancel'**।")
                }

                return ChatOrderStepResult(
                    botResponse = summary.trim(),
                    newFlowState = ChatOrderFlowState.CONFIRMING_ORDER,
                    newDraft = updatedDraft,
                    newSuggestedReplies = listOf("হ্যাঁ, অর্ডার কনফার্ম করুন", "বাতিল করুন")
                )
            }

            ChatOrderFlowState.CONFIRMING_ORDER -> {
                if (isConfirmIntent(trimmed)) {
                    val phone = currentDraft.customerPhone.ifBlank { userProfile.phone }
                    val cleanPhone = extractPhone(phone)
                    if (cleanPhone == null || cleanPhone.length != 11) {
                        return ChatOrderStepResult(
                            botResponse = "অর্ডার নিশ্চিত করার জন্য আপনার সক্রিয় ১১-সংখ্যার মোবাইল নম্বরটি লিখুন (যেমন: 017XXXXXXXX):",
                            newFlowState = ChatOrderFlowState.ASKING_PHONE,
                            newDraft = currentDraft,
                            newSuggestedReplies = if (userProfile.phone.isNotBlank()) listOf(userProfile.phone, "বাতিল করুন") else listOf("বাতিল করুন")
                        )
                    }
                    val updatedDraft = currentDraft.copy(customerPhone = cleanPhone)
                    return ChatOrderStepResult(
                        botResponse = "⏳ আপনার মোবাইল নম্বরে ($cleanPhone) ৬-সংখ্যার OTP কোড পাঠানো হচ্ছে, অনুগ্রহ করে কয়েক সেকেন্ড অপেক্ষা করুন...",
                        newFlowState = ChatOrderFlowState.AWAITING_OTP,
                        newDraft = updatedDraft,
                        newSuggestedReplies = listOf("বাতিল করুন"),
                        shouldSendOtp = true,
                        otpPhoneToSend = cleanPhone
                    )
                } else if (isCancelIntent(trimmed)) {
                    return ChatOrderStepResult(
                        botResponse = "অর্ডার প্রক্রিয়া বাতিল করা হয়েছে এবং তথ্য মুছে দেওয়া হয়েছে। আপনার নতুন কোনো পণ্য অর্ডার বা অন্য কোনো বিষয়ে জানার থাকলে নিঃসংকোচে বলুন।",
                        newFlowState = ChatOrderFlowState.NONE,
                        newDraft = ChatOrderDraft(),
                        newSuggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "bKash পেমেন্ট কিভাবে করবো?", "অর্ডার ট্র্যাকিং"),
                        shouldPassToBackendAssistant = false
                    )
                } else {
                    return ChatOrderStepResult(
                        botResponse = "অর্ডারটি নিশ্চিত করতে দয়া করে **'হ্যাঁ'** অথবা **'Yes'** লিখুন। আর বাতিল করতে চাইলে **'বাতিল'** লিখুন।",
                        newFlowState = ChatOrderFlowState.CONFIRMING_ORDER,
                        newDraft = currentDraft,
                        newSuggestedReplies = listOf("হ্যাঁ, অর্ডার কনফার্ম করুন", "বাতিল করুন")
                    )
                }
            }

            ChatOrderFlowState.AWAITING_OTP -> {
                if (isCancelIntent(trimmed)) {
                    return ChatOrderStepResult(
                        botResponse = "অর্ডার প্রক্রিয়া বাতিল করা হয়েছে। নতুন কোনো পণ্য বা তথ্যের জন্য নিঃসংকোচে বলুন।",
                        newFlowState = ChatOrderFlowState.NONE,
                        newDraft = ChatOrderDraft(),
                        newSuggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "সাহায্য চাই")
                    )
                }

                if (isResendOtpIntent(trimmed)) {
                    val phone = currentDraft.customerPhone.ifBlank { userProfile.phone }
                    val cleanPhone = extractPhone(phone) ?: phone
                    return ChatOrderStepResult(
                        botResponse = "⏳ আপনার মোবাইল নম্বরে ($cleanPhone) পুনরায় ৬-সংখ্যার OTP কোড পাঠানো হচ্ছে...",
                        newFlowState = ChatOrderFlowState.AWAITING_OTP,
                        newDraft = currentDraft,
                        newSuggestedReplies = listOf("বাতিল করুন"),
                        shouldSendOtp = true,
                        otpPhoneToSend = cleanPhone
                    )
                }

                val newPhone = extractPhone(trimmed)
                if (newPhone != null && newPhone.length == 11 && newPhone != currentDraft.customerPhone) {
                    val updatedDraft = currentDraft.copy(customerPhone = newPhone)
                    return ChatOrderStepResult(
                        botResponse = "⏳ আপনার নতুন মোবাইল নম্বরে ($newPhone) ৬-সংখ্যার OTP কোড পাঠানো হচ্ছে...",
                        newFlowState = ChatOrderFlowState.AWAITING_OTP,
                        newDraft = updatedDraft,
                        newSuggestedReplies = listOf("বাতিল করুন"),
                        shouldSendOtp = true,
                        otpPhoneToSend = newPhone
                    )
                }

                val otpCode = extractOtpCode(trimmed)
                if (otpCode != null) {
                    return ChatOrderStepResult(
                        botResponse = "⏳ আপনার OTP কোড ($otpCode) যাচাই করা হচ্ছে, অনুগ্রহ করে কয়েক সেকেন্ড অপেক্ষা করুন...",
                        newFlowState = ChatOrderFlowState.AWAITING_OTP,
                        newDraft = currentDraft,
                        newSuggestedReplies = emptyList(),
                        otpCodeToVerify = otpCode
                    )
                }

                // Any other message without valid OTP - strictly refuse to place order
                return ChatOrderStepResult(
                    botResponse = "⚠️ নিরাপত্তা ও অর্ডার নিশ্চিতকরণের জন্য মোবাইল নম্বরের ৬-সংখ্যার OTP যাচাই করা বাধ্যতামূলক। OTP যাচাই ছাড়া কোনোভাবেই অর্ডার প্লেস করা সম্ভব নয়।\n\nঅনুগ্রহ করে আপনার মোবাইলে (${currentDraft.customerPhone}) পাঠানো ৬-সংখ্যার OTP কোডটি চ্যাটে লিখে পাঠান (যেমন: 123456)।\n\n*(কোড না পেলে 'OTP আবার পাঠান' লিখুন অথবা বাতিল করতে 'বাতিল করুন' লিখুন)*",
                    newFlowState = ChatOrderFlowState.AWAITING_OTP,
                    newDraft = currentDraft,
                    newSuggestedReplies = listOf("OTP আবার পাঠান", "বাতিল করুন")
                )
            }

            ChatOrderFlowState.ORDER_FAILED -> {
                if (isConfirmIntent(trimmed) || trimmed.lowercase().contains("retry") || trimmed.contains("চেষ্টা")) {
                    val phone = currentDraft.customerPhone.ifBlank { userProfile.phone }
                    val cleanPhone = extractPhone(phone) ?: phone
                    return ChatOrderStepResult(
                        botResponse = "⏳ অর্ডার সম্পন্ন করার জন্য আপনার নম্বরে ($cleanPhone) পুনরায় ভেরিফিকেশন কোড পাঠানো হচ্ছে...",
                        newFlowState = ChatOrderFlowState.AWAITING_OTP,
                        newDraft = currentDraft,
                        newSuggestedReplies = listOf("বাতিল করুন"),
                        shouldSendOtp = true,
                        otpPhoneToSend = cleanPhone
                    )
                } else {
                    return ChatOrderStepResult(
                        botResponse = "অর্ডার বাতিল করা হয়েছে। আপনার অন্য কোনো প্রশ্ন থাকলে জানাতে পারেন।",
                        newFlowState = ChatOrderFlowState.NONE,
                        newDraft = ChatOrderDraft(),
                        newSuggestedReplies = listOf("🛒 প্রোডাক্ট অর্ডার করতে চাই", "ডেলিভারি চার্জ কত?", "সাহায্য চাই")
                    )
                }
            }

            ChatOrderFlowState.SUBMITTING_ORDER -> {
                return ChatOrderStepResult(
                    botResponse = "অর্ডার ইতিমধ্যে সাবমিট হচ্ছে, অনুগ্রহ করে অপেক্ষা করুন...",
                    newFlowState = ChatOrderFlowState.SUBMITTING_ORDER,
                    newDraft = currentDraft,
                    newSuggestedReplies = emptyList()
                )
            }
        }
    }
}
