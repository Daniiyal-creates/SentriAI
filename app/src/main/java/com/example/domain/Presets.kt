package com.example.domain

import com.example.data.model.PresetSample

object Presets {
    val SAMPLE_SCENARIOS = listOf(
        PresetSample(
            id = "usps_smish",
            title = "USPS Package Fee",
            tag = "Smishing",
            category = "Delivery",
            text = "[USPS Alert]: Your package #9400111899562 cannot be delivered due to an incomplete street address. Please update your delivery details and pay the \$1.45 redelivery fee within 12 hours at: https://usps-redelivery-notice.top/track to avoid package return.",
            iconName = "LocalShipping"
        ),
        PresetSample(
            id = "bank_freeze",
            title = "Bank Account Lock",
            tag = "Urgency / Phishing",
            category = "Banking",
            text = "CHASE BANK SECURITY: Unusual debit of \$948.50 detected at Walmart Online. If this was not you, reply STOP or immediately verify your identity and cancel at http://192.168.1.104/chase-auth-verify.php to prevent total account suspension.",
            iconName = "AccountBalance"
        ),
        PresetSample(
            id = "whatsapp_mom",
            title = "WhatsApp 'Hi Mum'",
            tag = "Social Engineering",
            category = "Impersonation",
            text = "Hi Mum, I dropped my phone down the toilet and broke it. I'm using a friend's spare phone with this temporary number. Can you WhatsApp me on +44 7700 900123 as soon as you see this? I urgently need help paying my rent invoice today.",
            iconName = "Chat"
        ),
        PresetSample(
            id = "crypto_job",
            title = "Telegram Remote Job",
            tag = "Financial Trap",
            category = "Employment",
            text = "🌟 Amazon Global HR: We offer flexible remote product review roles! Earn \$300-\$800 daily working 1 hour on your phone. Daily payouts in USDT. No experience required. To activate your merchant task wallet, deposit a \$50 refundable bond on Telegram: @amazon_recruit_hr.",
            iconName = "Work"
        ),
        PresetSample(
            id = "paypal_invoice",
            title = "PayPal Fake Invoice",
            tag = "Invoice Scam",
            category = "Billing",
            text = "PayPal Notice: You have sent a payment of \$780.00 to Bitcoin Exchange Ltd (Order ID: #PP-99418). If you did not authorize this charge, call our Fraud Prevention Desk immediately at +1-888-555-0199 within 2 hours to cancel the transaction.",
            iconName = "Receipt"
        ),
        PresetSample(
            id = "safe_flight",
            title = "Legitimate Flight Alert",
            tag = "Safe Message",
            category = "Travel",
            text = "Delta Air Lines: Flight DL 1842 to Seattle (SEA) is on time for departure at 3:15 PM from Gate B22. Baggage drop closes 45 minutes prior. View boarding pass in your Delta Fly app.",
            iconName = "Flight"
        )
    )
}
