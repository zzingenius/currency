package com.jieun.currency.data

import android.util.Log
import com.google.gson.Gson
import com.jieun.currency.data.model.CurrencyResponse
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

class CurrencyTask {
    // OkHttp 참고 예제 : https://oscarstory.tistory.com/70#google_vignette
    // OkHttp 참고 예제 : https://blog.naver.com/jcosmoss/221455368269

    private val client = OkHttpClient()
    private val gson = Gson()

    fun getLiveRates(apiKey: String, callback: (CurrencyResponse?) -> Unit){
//        val url = "https://api.currencylayer.com/convert?access_key=$apiKey&from=USD&to=$country&amount=$amount"
        val url = "http://apilayer.net/api/live?access_key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback{
            override fun onFailure(call: Call, e: IOException) {
                Log.e("CurrencyTask", "요청 실패: ${e.message}")
                callback(null)            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (it.isSuccessful) {
                        val body = it.body?.string()
                        val result = gson.fromJson(body, CurrencyResponse::class.java)
                        callback(result)
                    } else {
                        callback(null)
                    }
                }
            }
        })

    }
}