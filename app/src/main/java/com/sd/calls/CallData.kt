package com.sd.calls

import android.content.Context
import android.net.Uri
import android.provider.CallLog
import android.provider.ContactsContract.PhoneLookup
import android.telephony.PhoneNumberUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Call(val number: String, val name: String?, val date: Long, val type: Int) {
    fun time(): String = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(date))
    fun kind() = when (type) {
        CallLog.Calls.INCOMING_TYPE -> "واردة"
        CallLog.Calls.OUTGOING_TYPE -> "صادرة"
        CallLog.Calls.MISSED_TYPE -> "فائتة"
        else -> "أخرى"
    }
}

fun readLog(context: Context): List<Call> {
    val list = mutableListOf<Call>()
    val columns = arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.CACHED_NAME,
        CallLog.Calls.DATE, CallLog.Calls.TYPE)
    context.contentResolver.query(CallLog.Calls.CONTENT_URI, columns,
        null, null, "${CallLog.Calls.DATE} DESC")?.use {
        while (it.moveToNext())
            list.add(Call(it.getString(0) ?: "", it.getString(1), it.getLong(2), it.getInt(3)))
    }
    return list
}

fun history(context: Context, number: String) =
    readLog(context).filter { PhoneNumberUtils.compare(it.number, number) }

fun contactName(context: Context, number: String): String? {
    val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
    context.contentResolver.query(uri, arrayOf(PhoneLookup.DISPLAY_NAME),
        null, null, null)?.use { if (it.moveToFirst()) return it.getString(0) }
    return null
}
