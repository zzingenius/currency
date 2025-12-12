package com.jieun.currency

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.jieun.currency.data.CurrencyTask
import com.jieun.currency.databinding.ActivityMainBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    /**

     기본적인 기능은 다 끝낫음!! api 연결하는 거랑 기타 등등

     내일 해야 할 것
     1. 완료버튼 & 백그라운드 클릭 시 키보드 내려가게
     (에디트 클릭 시 숫자 키보드만 뜨게 할 수 있는지 알아보기)
     2. 예외처리
     - 숫자 입력하는 거 0 밑으로 하거나 10,000 이상 입력 시 오류 메세지 출력 (팝업이나 토스트)

     +) amount (https://currencylayer.com/documentation)
     https://api.currencylayer.com/convert?from=EUR&to=GBP&amount=100
     이거로 하면 환율이랑 변환값 바로 리턴하는지 확인해보고 맞으면 바꿔보기

     +) 코루틴..... 속성 공부..

     +) 퍼블릭으로 제출 시 테스트 가능한가?? 토큰 숨겨도 되는지 여쭤보기
     */
    private val currencyTask = CurrencyTask()
    private val API_KEY: String = "-"
    private var country: String  = "KRW"//수취국가

    private var timestamp: Long = 0
    private var exchange_rate: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fetchData("USD$country")

        //스피너 사용법 참고 : https://black-jin0427.tistory.com/222
        val spinner = findViewById<Spinner>(R.id.spinner)
        val items = resources.getStringArray(R.array.items)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)

        spinner.adapter = adapter
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when(position){
                    0 -> {
                        country = "KRW"
                    }
                    1 -> {
                        country = "JPY"
                    }
                    2 -> {
                        country = "PHP"
                        Toast.makeText(this@MainActivity, items[2], Toast.LENGTH_SHORT).show()
                        //필리핀
                    }
                    else -> {

                    }

                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val enter = binding.edit.text.toString()

        binding.button.setOnClickListener {
            binding.tvResult.visibility = View.VISIBLE
            fetchData("USD$country")

            val input = binding.edit.text.toString().toDoubleOrNull() ?:0.0
            val result = DecimalFormat("#,##0.00").format(input*exchange_rate)
            Log.d("input", input.toString())

            binding.tvResult.text = "수취금액은 $result $country 입니다"
        }

    }
    private fun fetchData(getCountry: String){
        currencyTask.getLiveRates(API_KEY){ response ->
            runOnUiThread {
                if(response != null){
                    timestamp = response.timestamp
                    exchange_rate = response.quotes[getCountry] ?: 0.0
                    val time = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(timestamp * 1000)

                    val rateFormat = DecimalFormat("#,##0.00").format(exchange_rate)
                    binding.tvDate.text = "조회시간 : $time"
                    binding.tvGetExchange.text = "$rateFormat $country/USD"


                }
            }
        }
    }


}