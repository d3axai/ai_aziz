package com.aziz.ai.data

import com.aziz.ai.domain.*
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.*
import org.json.JSONException
import org.json.JSONObject

/** Private cache mailbox for adb run-as. Only one request may be active. */
class UsbGateway(private val directory: File) : ChatGateway {
    override suspend fun ask(text: String): Reply = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val request = File(directory, "aziz-request.json")
        val temp = File(directory, "aziz-request.tmp")
        val response = File(directory, "aziz-reply-$id")
        try {
            directory.listFiles()?.filter { it.name.startsWith("aziz-reply-") }?.forEach { it.delete() }
            val body = JSONObject().put("text", text).put("id", id)
                .put("created", System.currentTimeMillis() / 1000)
            temp.writeText(body.toString())
            if (!temp.renameTo(request)) throw IOException()
            repeat(240) {
                delay(500)
                if (response.isFile) {
                    val result = JSONObject(response.readText())
                    if (result.getString("id") != id) return@withContext Reply(Status.Failure)
                    return@withContext when {
                        result.has("answer") -> Reply(Status.Idle, result.getString("answer"))
                        result.optString("code") == "credit_balance_exhausted" -> Reply(Status.Credit)
                        result.optInt("error") == 429 -> Reply(Status.Limit)
                        else -> Reply(Status.Failure)
                    }
                }
            }
            Reply(Status.Unavailable)
        } catch (e: IOException) {
            Reply(Status.Failure)
        } catch (e: JSONException) {
            Reply(Status.Failure)
        } finally {
            request.delete()
            temp.delete()
            response.delete()
        }
    }
}
