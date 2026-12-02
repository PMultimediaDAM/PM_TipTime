// region 📘 EXPLICACIÓN GENERAL (pulsa el "–" de la izquierda para contraer)
// =====================================================================
//  Tiptime.kt  —  EXPLICADO "PARA TONTOS"
//  Tema del ejercicio: VARIABLES DE ESTADO y RECOMPOSICIÓN
// =====================================================================
//
//  ¿QUÉ HACE ESTE ARCHIVO?
//  Es la pantalla de la CALCULADORA DE PROPINAS:
//    1) Escribes cuánto ha costado la cuenta (por ejemplo 100).
//    2) Al momento, sin pulsar ningún botón, aparece la propina del 15 %
//       (por ejemplo "15,00 €").
//
//  ¿CÓMO SE VE?
//     ┌──────────────────────────────────┐
//     │ Calculate Tip                    │  <- Text (título, pegado a la izquierda)
//     │ ┌──────────────────────────────┐ │
//     │ │ Introducir cantidad          │ │  <- EditarNumeroTexto (un TextField)
//     │ │ 100                          │ │
//     │ └──────────────────────────────┘ │
//     │      Tipo cambio: 15,00 €        │  <- Text grande con la propina
//     │                                  │  <- Spacer de 150dp
//     └──────────────────────────────────┘
//
//  🧠 LAS DOS IDEAS CLAVE DE ESTE EJERCICIO
//
//  1) VARIABLE DE ESTADO  (mutableStateOf)
//     Es una variable "VIGILADA". Compose apunta qué partes de la pantalla
//     la leen, y cuando su valor CAMBIA, avisa: "¡hay que redibujar!".
//     Una variable normal (var x = "") cambia en silencio: la pantalla
//     NO se entera y no se actualiza.
//
//  2) RECOMPOSICIÓN
//     Es cuando Compose VUELVE A EJECUTAR la función @Composable entera
//     (desde arriba) para pintar la pantalla con los valores nuevos.
//     ⚠️ Por eso hace falta "remember": sin él, al volver a ejecutar la
//        función, la variable se crearía otra vez desde cero y perderías
//        lo que habías escrito.
//
//  🔁 EL CICLO COMPLETO (léelo despacio, es TODO el ejercicio):
//
//     Tecleas "1" en la caja
//        │
//        ▼
//     TextField llama a onValueChange("1")              (EditarNumeroTexto)
//        │
//        ▼
//     valorCambio = { cantidadIntroducida = it }        (TipTimeLayout)
//        │  -> la variable de estado pasa de "" a "1"
//        ▼
//     Compose detecta el cambio  ──>  RECOMPOSICIÓN
//        │  -> TipTimeLayout() se ejecuta OTRA VEZ desde arriba
//        ▼
//     remember devuelve "1" (no lo reinicia)
//     cantidad = 1.0   ->   tipo = "0,15 €"
//        │
//        ▼
//     El TextField muestra "1" y el Text muestra "Tipo cambio: 0,15 €"
//
//  📦 STATE HOISTING ("subir el estado")
//     La variable vive en el PADRE (TipTimeLayout), no en el hijo
//     (EditarNumeroTexto). El hijo sólo:
//        - MUESTRA lo que le pasan       -> cantidadIntroducida
//        - AVISA cuando el usuario escribe -> valorCambio(it)
//     Así el padre puede usar el mismo dato para calcular la propina.
//
//  ¿DÓNDE SE CONECTA?
//     MainActivity -> setContent { TipTimeTheme { Surface { TipTimeLayout() } } }
//     Los textos ("Calculate Tip", "Introducir cantidad", "Tipo cambio: %s")
//     están en  res/values/strings.xml
// =====================================================================
// endregion

package com.example.tiptime.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiptime.R
import com.example.tiptime.ui.theme.TipTimeTheme
import java.text.NumberFormat



@Composable
fun TipTimeLayout() {

    var cantidadIntroducida  by remember {mutableStateOf(" ")} // variable  de estado


    val cantidad = cantidadIntroducida.toDoubleOrNull()?: 0.0
    val tipo = calcularTipo(cantidad)


    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(horizontal = 40.dp)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = stringResource(R.string.calculate_tip),
            modifier = Modifier
                .padding(bottom = 16.dp, top = 40.dp)
                .align(alignment = Alignment.Start)
        )


        EditarNumeroTexto(
            cantidadIntroducida= cantidadIntroducida,
            valorCambio = {cantidadIntroducida = it}

        )


        Text(
            text = stringResource(R.string.tip_amount,tipo), //llamaria al metodo calculartipo
            style = MaterialTheme.typography.displaySmall
        )


        Spacer(modifier = Modifier.height(150.dp))
    }
}


private fun calculateTip(amount: Double, tipPercent: Double = 15.0): String {
    val tip = tipPercent / 100 * amount
    return NumberFormat.getCurrencyInstance().format(tip)
}


@Preview(showBackground = true)
@Composable
fun TipTimeLayoutPreview() {
    TipTimeTheme {
        TipTimeLayout()
    }
}


@Composable
fun EditarNumeroTexto (
    cantidadIntroducida : String,
    valorCambio:(String) -> Unit,
    modifier: Modifier = Modifier
) {

    TextField(
        label = {
            Text(stringResource(R.string.bill_amount))
        } ,
        value = cantidadIntroducida,
        onValueChange = valorCambio,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}


private fun calcularTipo(cantidad : Double, tipPorcentaje : Double = 15.0): String{
    val tipo = tipPorcentaje/100*cantidad
    return NumberFormat.getCurrencyInstance().format(tipo)
}

