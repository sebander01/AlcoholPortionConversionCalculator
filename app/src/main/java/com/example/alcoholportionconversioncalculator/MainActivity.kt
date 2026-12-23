package com.example.alcoholportionconversioncalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alcoholportionconversioncalculator.ui.theme.AlcoholPortionConversionCalculatorTheme
import kotlin.math.round

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlcoholPortionConversionCalculatorTheme {
                AlcoholPortionConversionCalculatorApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun AlcoholPortionConversionCalculatorApp() {
    var currentDestination by rememberSaveable { mutableStateOf(BottomBar.CALCULATOR_PAGE) }

    //User settings
    //Remembers if we have the setting selected for auto converting
    val autoConvertSmallPercentages = rememberSaveable {mutableStateOf(true)}
    //How many decimals we would like to round cups to
    val decimalsToRoundFrom = rememberSaveable { mutableIntStateOf(value = 1) }
    //If we don't want to round at all
    val decimalRoundingOff = rememberSaveable {mutableStateOf(false)}

    //Store calculator text here so that it's remembered between pages
    val abvText = rememberTextFieldState( initialText = "0.00")
    val ouncesText = rememberTextFieldState( initialText = "0.00")
    val resultText = rememberTextFieldState( initialText = "0.00")

    //Set up the navigation bar so that it sits on the bottom of the screen
    NavigationSuiteScaffold(
        layoutType = NavigationSuiteType.NavigationBar,
        navigationSuiteItems = {
            BottomBar.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        //This languages version of switch statement
        //When in the state of our calculator page we are on that page
        when(currentDestination) {
            BottomBar.CALCULATOR_PAGE -> {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        //Arrange properly along the center line using a column so that it's the same on all phones
                        Column(modifier = Modifier.fillMaxSize().padding(innerPadding),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center)
                        //Actual code for what the page does
                        {
                            //Create the title for the page
                            Text(
                                text = "Alcohol\nPortion\nCalculator",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Normal,
                                textAlign = TextAlign.Center,
                                fontSize = 50.sp,
                                lineHeight = 70.sp,
                                modifier = Modifier.offset(0.dp, (-150).dp)
                            )

                            //Total ABV%
                            TextField(
                                state = abvText,
                                textStyle = TextStyle(color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                                label = {Text("Total ABV", fontSize = 20.sp, modifier = Modifier.offset(20.dp))},
                                suffix = {Text(text = "%")},
                                modifier = Modifier.offset((-100).dp, (-100).dp).widthIn(100.dp),
                                readOnly = false,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )

                            //Total Ounces
                            TextField(
                                state = ouncesText,
                                textStyle = TextStyle(color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                                label = {Text("Total Ounces", fontSize = 20.sp, modifier = Modifier.offset(20.dp))},
                                suffix = {Text(text = "oz")},
                                modifier = Modifier.offset(100.dp, (-164).dp).widthIn(100.dp),
                                readOnly = false,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )

                            //Button
                            Button(onClick = {resultText.setTextAndPlaceCursorAtEnd(CalculationAlcoholPortion(ouncesText.text.toString().toFloatOrNull(),
                                abvText.text.toString().toFloatOrNull(),
                                autoConvertSmallPercentages,
                                decimalsToRoundFrom,
                                decimalRoundingOff))},
                                modifier = Modifier.offset(0.dp,(-130).dp)) { Text(text = "Get Result", fontSize = 20.sp)}

                            //Result field
                            TextField(state = resultText,
                                suffix = {Text(text = "Cups/Portions")},
                                textStyle = TextStyle(color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                                modifier = Modifier.offset(0.dp,(-100).dp),
                                readOnly = true)
                        }

                    }


            }

            BottomBar.RECIPES_PAGE -> TODO()
            BottomBar.CHART_PAGE -> TODO()
        }
    }
}

//Pages for tabs at the bottom of the screen
enum class BottomBar(
    val label: String,
    val icon: Int,
) {
    CALCULATOR_PAGE("Calculator", R.drawable.ic_home),
    RECIPES_PAGE("Recipes", R.drawable.ic_favorite),
    CHART_PAGE("Reference Chart", R.drawable.ic_account_box),
}

//Calculates the portion of alcohol that you will be drinking and returns it as cups or portions
fun CalculationAlcoholPortion(ounces: Float?, abv: Float?, autoConvert: MutableState<Boolean>, roundedTo: MutableIntState, roundingOff: MutableState<Boolean>): String {
    val oz: Float
    var alcPerc: Float

    //Convert from nullable to non-nullable
    oz = NullableFloatPointToNonNullable(ounces)
    alcPerc = NullableFloatPointToNonNullable(abv)

    //Validate
    //If alcohol % is higher than the most alcoholic drink in the world assume it's incorrectly formated
    if (alcPerc > 0.999 && autoConvert.value)
        //Express the % so we can use it
        alcPerc /= 100

    //Ounces drank * % of alcohol / 0.60 the amount of alcohol in a fluid ounce
    val result = oz * alcPerc / 0.60

    //If rounding is enabled
    if(!roundingOff.value)
        //Return the result as number of cups
        return String.format("%.${roundedTo.intValue}f",result)
    //If rounding is disabled
    else
        //Return the result as number of cups
        return result.toString()
}

//Translate non-nullable float to regular nullable float
fun NullableFloatPointToNonNullable(number: Float?): Float{
    val tempNum: Float

    //If the given number is not null
    if(number != null)
        //Place it in a variable that can't be null
        tempNum = number
    //Else
    else
        //We assume null is 0
        tempNum = 0.0f

    //Return null
    return tempNum

}