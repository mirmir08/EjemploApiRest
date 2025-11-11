package com.example.ejemploapirest

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken
import com.google.gson.Gson
import org.json.JSONArray
import org.json.JSONObject
import java.lang.reflect.Method


class MainActivity : AppCompatActivity() {

    lateinit var spn1: Spinner
    lateinit var txt1: TextView

    lateinit var adaptador1: ArrayAdapter<Categoria>

    lateinit var url: String

    lateinit var requesQueue: RequestQueue
    lateinit var stringRequest: StringRequest
    lateinit var objetoJson: JSONObject
    lateinit var articulosJson: JSONArray


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        spn1 = findViewById(R.id.spiner)
        txt1 = findViewById(R.id.textview)


        adaptador1 = ArrayAdapter<Categoria>(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
            Categoria.datos)

        spn1.adapter=adaptador1

        spn1.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                url = "http://192.168.8.5/android/ejemploJSON.php"

                requesQueue = Volley.newRequestQueue(this@MainActivity)

                stringRequest = object : StringRequest(Method.GET,url, Response.Listener{
                    objetoJson = JSONObject(it)
                    articulosJson = objetoJson.getJSONArray("articles")

                    var listaArticulos = mutableListOf<Articles>()

                    txt1.text = ""

                    for(i in 0 until articulosJson.length()){
                        //Pasarlo directamente al txt1 desde el objeto json
                        //txt1.append("${articulosJson.getJSONObject(i).getString("autor")} , ${articulosJson.getJSONObject(i).getString("title")} \n")
                        //Pasarlo a una listamutable y de alli mandarlo al textview
                        val autor = articulosJson.getJSONObject(i).getString("autor")
                        val title = articulosJson.getJSONObject(i).getString("title")


                        listaArticulos.add(Articles(autor,title))

                        txt1.append("${listaArticulos.get(i).autor}, ${listaArticulos.get(i).title}\n")





                    }
                    //Pasarlo directamente a la sista mutables sin usar un for
                    val tipo = object : TypeToken<List<Articles>>(){}.type

                    listaArticulos = Gson().fromJson(articulosJson.toString(), tipo)




                    //txt1.text = objetoJson.getJSONArray("articles").toString()



                },
                    Response.ErrorListener{

                    }){
                    override fun getParams(): Map<String?,String?>?{
                        return super.getParams()
                    }
                    override fun getHeaders(): MutableMap<String,String>{
                        val headers: HashMap<String, String> = HashMap()
                        headers["User-Agent"] = "Mozilla/5.0"
                        return headers
                    }
                }
                requesQueue.add(stringRequest)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }

        }


    }
}