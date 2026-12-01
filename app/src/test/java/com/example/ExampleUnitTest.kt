package com.example

import com.example.data.model.UserProfile
import com.example.data.repository.SeedData
import com.example.ui.viewmodel.ChatOrderDraft
import com.example.ui.viewmodel.ChatOrderFlowState
import com.example.ui.viewmodel.ChatOrderManager
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    private val allProducts = SeedData.initialProducts
    private val testUser = UserProfile(fullName = "Rahim Ahmed", phone = "01711223344")

    @Test
    fun testOilSprayerMatchesCorrectlyAndNeverSelectsKeyboard() {
        // Find keyboard ID
        val keyboard = allProducts.find { it.title.contains("Keyboard", ignoreCase = true) }!!
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!

        // Case 1: User types "oil sprayer" while activeProductId was keyboard
        val result = ChatOrderManager.processMessage(
            userMessage = "oil sprayer",
            currentState = ChatOrderFlowState.NONE,
            currentDraft = ChatOrderDraft(),
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = keyboard.id
        )

        assertEquals(ChatOrderFlowState.ASKING_QUANTITY, result.newFlowState)
        assertEquals(oilSprayer.id, result.newDraft.product?.id)
        assertNotEquals(keyboard.id, result.newDraft.product?.id)
    }

    @Test
    fun testBengaliOilSprayerMatchesCorrectProduct() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!

        val result = ChatOrderManager.processMessage(
            userMessage = "আমি তেল স্প্রেয়ার অর্ডার করতে চাই",
            currentState = ChatOrderFlowState.NONE,
            currentDraft = ChatOrderDraft(),
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = null
        )

        assertEquals(ChatOrderFlowState.ASKING_QUANTITY, result.newFlowState)
        assertEquals(oilSprayer.id, result.newDraft.product?.id)
    }

    @Test
    fun testNonExistentProductDoesNotGuessOrSelectAnyProduct() {
        val keyboard = allProducts.find { it.title.contains("Keyboard", ignoreCase = true) }!!

        val result = ChatOrderManager.processMessage(
            userMessage = "non_existent_gadget_xyz987",
            currentState = ChatOrderFlowState.NONE,
            currentDraft = ChatOrderDraft(),
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = keyboard.id
        )

        // Must NOT select keyboard and must NOT proceed to ASKING_QUANTITY
        assertNull(result.newDraft.product)
        assertEquals(ChatOrderFlowState.SELECTING_PRODUCT, result.newFlowState)
        assertTrue(result.botResponse?.contains("খুঁজে পাওয়া যায়নি") == true)
    }

    @Test
    fun testExtractOptionIndexDoesNotMistakeQuantityForOptionIndex() {
        // "1 oil sprayer" contains "oil sprayer", so it should NOT be interpreted as option 1
        val index = ChatOrderManager.extractOptionIndex("1 oil sprayer", 3)
        assertNull(index)

        // Standalone "1" or "১" or "1." should be interpreted as option 0
        assertEquals(0, ChatOrderManager.extractOptionIndex("1", 3))
        assertEquals(0, ChatOrderManager.extractOptionIndex("১", 3))
        assertEquals(1, ChatOrderManager.extractOptionIndex("২", 3))
        assertEquals(0, ChatOrderManager.extractOptionIndex("1. Cooking Oil Sprayer", 3))
    }

    @Test
    fun testSelectingProductStateWithOilSprayerQuery() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val popularCandidates = allProducts.take(3) // Doesn't include oil sprayer

        val result = ChatOrderManager.processMessage(
            userMessage = "oil sprayer",
            currentState = ChatOrderFlowState.SELECTING_PRODUCT,
            currentDraft = ChatOrderDraft(candidateProducts = popularCandidates),
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = null
        )

        assertEquals(ChatOrderFlowState.ASKING_QUANTITY, result.newFlowState)
        assertEquals(oilSprayer.id, result.newDraft.product?.id)
    }

    @Test
    fun testQuickInquiryDeliveryChargeDuringAskingQuantityDoesNotAssumeQuantityOrAdvanceFlow() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draft = ChatOrderDraft(product = oilSprayer)

        // Customer clicks "ডেলিভারি চার্জ কত?" when AI asked for quantity
        val result = ChatOrderManager.processMessage(
            userMessage = "ডেলিভারি চার্জ কত?",
            currentState = ChatOrderFlowState.ASKING_QUANTITY,
            currentDraft = draft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = oilSprayer.id
        )

        // Must answer delivery charge directly and NOT advance to ASKING_NAME!
        assertNotEquals(ChatOrderFlowState.ASKING_NAME, result.newFlowState)
        assertTrue(result.botResponse?.contains("৭০") == true || result.botResponse?.contains("ডেলিভারি চার্জ") == true)
        // Must provide resume / cancel pill options
        assertTrue(result.newSuggestedReplies.contains("বাতিল করুন"))
    }

    @Test
    fun testQuickInquiryPaymentMethodDuringOrderFlowDirectlyAnswers() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draft = ChatOrderDraft(product = oilSprayer)

        val result = ChatOrderManager.processMessage(
            userMessage = "bKash পেমেন্ট কিভাবে করবো?",
            currentState = ChatOrderFlowState.ASKING_QUANTITY,
            currentDraft = draft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = oilSprayer.id
        )

        assertNotEquals(ChatOrderFlowState.ASKING_NAME, result.newFlowState)
        assertTrue(result.botResponse?.contains("ক্যাশ অন ডেলিভারি") == true || result.botResponse?.contains("bKash") == true)
    }

    @Test
    fun testCancellationCompletelyResetsStateAndClearsDraft() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draft = ChatOrderDraft(product = oilSprayer, quantity = 2, customerName = "Rahim")

        // User clicks "বাতিল করুন"
        val result = ChatOrderManager.processMessage(
            userMessage = "বাতিল করুন",
            currentState = ChatOrderFlowState.ASKING_PHONE,
            currentDraft = draft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = oilSprayer.id
        )

        assertEquals(ChatOrderFlowState.NONE, result.newFlowState)
        assertNull(result.newDraft.product)
        assertTrue(result.botResponse?.contains("বাতিল করা হয়েছে") == true)

        // Next message is a fresh inquiry
        val nextResult = ChatOrderManager.processMessage(
            userMessage = "ডেলিভারি চার্জ কত?",
            currentState = result.newFlowState,
            currentDraft = result.newDraft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = null
        )

        assertEquals(ChatOrderFlowState.NONE, nextResult.newFlowState)
        assertNull(nextResult.newDraft.product)
        assertTrue(nextResult.botResponse?.contains("ডেলিভারি চার্জ") == true)
    }

    @Test
    fun testStartNewOrderButtonOverridesPreviousOrderFlow() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draft = ChatOrderDraft(product = oilSprayer, quantity = 1)

        val result = ChatOrderManager.processMessage(
            userMessage = "🛒 প্রোডাক্ট অর্ডার করতে চাই",
            currentState = ChatOrderFlowState.ASKING_NAME,
            currentDraft = draft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = oilSprayer.id
        )

        assertEquals(ChatOrderFlowState.SELECTING_PRODUCT, result.newFlowState)
        assertNull(result.newDraft.product)
        assertTrue(result.botResponse?.contains("কোন প্রোডাক্টটি অর্ডার করতে চান") == true)
    }

    @Test
    fun testConfirmOrderTriggersOtpWhenPhonePresent() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draft = ChatOrderDraft(
            product = oilSprayer,
            quantity = 1,
            customerName = "Arif Hasan",
            customerPhone = "01812345678",
            deliveryAddress = "Dhanmondi, Dhaka"
        )

        val result = ChatOrderManager.processMessage(
            userMessage = "হ্যাঁ, অর্ডার কনফার্ম করুন",
            currentState = ChatOrderFlowState.CONFIRMING_ORDER,
            currentDraft = draft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = oilSprayer.id
        )

        assertEquals(ChatOrderFlowState.AWAITING_OTP, result.newFlowState)
        assertTrue(result.shouldSendOtp)
        assertEquals("01812345678", result.otpPhoneToSend)
        assertNull(result.otpCodeToVerify)
    }

    @Test
    fun testConfirmOrderPromptsForPhoneWhenPhoneMissing() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draftWithoutPhone = ChatOrderDraft(
            product = oilSprayer,
            quantity = 1,
            customerName = "Arif Hasan",
            customerPhone = "",
            deliveryAddress = "Dhanmondi, Dhaka"
        )

        val userWithoutPhone = UserProfile(fullName = "Arif Hasan", phone = "")
        val result = ChatOrderManager.processMessage(
            userMessage = "হ্যাঁ",
            currentState = ChatOrderFlowState.CONFIRMING_ORDER,
            currentDraft = draftWithoutPhone,
            allProducts = allProducts,
            userProfile = userWithoutPhone,
            activeProductId = oilSprayer.id
        )

        assertEquals(ChatOrderFlowState.ASKING_PHONE, result.newFlowState)
        assertFalse(result.shouldSendOtp)
        assertTrue(result.botResponse?.contains("মোবাইল নম্বর") == true)
    }

    @Test
    fun testAwaitingOtpExtracts6DigitCode() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draft = ChatOrderDraft(
            product = oilSprayer,
            quantity = 1,
            customerName = "Arif Hasan",
            customerPhone = "01812345678",
            deliveryAddress = "Dhanmondi, Dhaka"
        )

        val result = ChatOrderManager.processMessage(
            userMessage = "কোড 482910",
            currentState = ChatOrderFlowState.AWAITING_OTP,
            currentDraft = draft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = oilSprayer.id
        )

        assertEquals("482910", result.otpCodeToVerify)
        assertFalse(result.shouldSendOtp)
    }

    @Test
    fun testAwaitingOtpRefusesBypassAndNeverPlacesOrder() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draft = ChatOrderDraft(
            product = oilSprayer,
            quantity = 1,
            customerName = "Arif Hasan",
            customerPhone = "01812345678",
            deliveryAddress = "Dhanmondi, Dhaka"
        )

        // User insists on placing order without OTP
        val result = ChatOrderManager.processMessage(
            userMessage = "OTP লাগবে না, এখনই কনফার্ম করে দাও",
            currentState = ChatOrderFlowState.AWAITING_OTP,
            currentDraft = draft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = oilSprayer.id
        )

        assertEquals(ChatOrderFlowState.AWAITING_OTP, result.newFlowState)
        assertNull(result.otpCodeToVerify)
        assertFalse(result.shouldSendOtp)
        assertTrue(result.botResponse?.contains("OTP যাচাই করা বাধ্যতামূলক") == true)
    }

    @Test
    fun testAwaitingOtpResendRequest() {
        val oilSprayer = allProducts.find { it.title.contains("Oil Sprayer", ignoreCase = true) }!!
        val draft = ChatOrderDraft(
            product = oilSprayer,
            quantity = 1,
            customerName = "Arif Hasan",
            customerPhone = "01812345678",
            deliveryAddress = "Dhanmondi, Dhaka"
        )

        val result = ChatOrderManager.processMessage(
            userMessage = "OTP আবার পাঠান",
            currentState = ChatOrderFlowState.AWAITING_OTP,
            currentDraft = draft,
            allProducts = allProducts,
            userProfile = testUser,
            activeProductId = oilSprayer.id
        )

        assertEquals(ChatOrderFlowState.AWAITING_OTP, result.newFlowState)
        assertTrue(result.shouldSendOtp)
        assertEquals("01812345678", result.otpPhoneToSend)
        assertNull(result.otpCodeToVerify)
    }

    @Test
    fun testExtractOtpCodeFormats() {
        assertEquals("123456", ChatOrderManager.extractOtpCode("123456"))
        assertEquals("123456", ChatOrderManager.extractOtpCode("কোড 123456"))
        assertEquals("123456", ChatOrderManager.extractOtpCode("123-456"))
        assertEquals("123456", ChatOrderManager.extractOtpCode("১২৩৪৫৬"))
        assertEquals("654321", ChatOrderManager.extractOtpCode("My OTP is 654321"))
        assertNull(ChatOrderManager.extractOtpCode("আমার ফোন 01812345678"))
        assertNull(ChatOrderManager.extractOtpCode("123"))
    }
}
