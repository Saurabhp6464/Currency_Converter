
package com.saurabhpatel.currencyconverter

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class RatesResponse(val base:String?, val rates: Map<String, Double>?)
interface Api { @GET("latest") suspend fun latest(@Query("base") base:String): RatesResponse }

class MainActivity : AppCompatActivity() {
  private val currencies = arrayOf("USD","INR","EUR","GBP","JPY")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    val amount:EditText = findViewById(R.id.editAmount)
    val from:Spinner = findViewById(R.id.spinnerFrom)
    val to:Spinner = findViewById(R.id.spinnerTo)
    val btn:Button = findViewById(R.id.btnConvert)
    val result:TextView = findViewById(R.id.txtResult)
    val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, currencies)
    from.adapter = adapter; to.adapter = adapter; from.setSelection(0); to.setSelection(1)
    val api = Retrofit.Builder().baseUrl("https://api.exchangerate.host/").addConverterFactory(GsonConverterFactory.create()).build().create(Api::class.java)
    btn.setOnClickListener {
      val amt = amount.text.toString().toDoubleOrNull() ?: 0.0
      val base = from.selectedItem.toString(); val target = to.selectedItem.toString()
      lifecycleScope.launch {
        try {
          val data = api.latest(base)
          val rate = data.rates?.get(target) ?: 0.0
          result.text = String.format("%s %s = %.2f %s", amt, base, amt * rate, target)
        } catch (e:Exception) { result.text = "Failed: ${e.message}" }
      }
    }
  }
}
