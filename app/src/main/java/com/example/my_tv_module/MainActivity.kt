package com.example.my_tv_module

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Checkbox
import androidx.tv.material3.CheckboxDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalTextStyle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import coil.compose.rememberAsyncImagePainter
import com.google.gson.Gson
import kotlinx.coroutines.delay
import androidx.compose.material3.Surface

import kotlin.collections.set

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
         val jsonString="""
             {
             "Status": "0",
             "Message": "Success",
             "BouquetDetails": [
             {
             "FLD_PRODUCT_NAME": "TEST BOUQUET ONE",
             "FLD_PRICE": "1500",
             "FLD_TYPE": "Bouquet"
             },
             {
             "FLD_PRODUCT_NAME": "TEST BOUQUET TWO",
             "FLD_PRODUCT_ID": "2502",
             "FLD_PRICE": "500",
             "FLD_TYPE": "Bouquet"
             },

             {
             "FLD_PRODUCT_NAME": "TEST BOUQUET THREE",
             "FLD_PRODUCT_ID": "2502",
             "FLD_PRICE": "500",
             "FLD_TYPE": "Bouquet"
             },

             {
             "FLD_PRODUCT_NAME": "TEST BOUQUET FOUR",
             "FLD_PRODUCT_ID": "2502",
             "FLD_PRICE": "500",
             "FLD_TYPE": "Bouquet"
             }


             ],
             "AlacarteDetails": [
             {
             "FLD_PRODUCT_NAME": "TEST ALACARTE ONE",
             "FLD_PRICE": "150",
             "FLD_TYPE": "alacarte"
             },
             {
             "FLD_PRODUCT_NAME": "TEST ALACARTE TWO",
             "FLD_PRODUCT_ID": "3502",
             "FLD_PRICE": "100",
             "FLD_TYPE": "alacarte"
             },
             {
             "FLD_PRODUCT_NAME": "TEST ALACARTE THREE",
             "FLD_PRODUCT_ID": "3503",
             "FLD_PRICE": "100",
             "FLD_TYPE": "alacarte"
             },
             {
             "FLD_PRODUCT_NAME": "TEST ALACARTE FOUR",
             "FLD_PRODUCT_ID": "3504",
             "FLD_PRICE": "50",
             "FLD_TYPE": "alacarte"
             },
             {
             "FLD_PRODUCT_NAME": "TEST ALACARTE FIVE",
             "FLD_PRODUCT_ID": "3505",
             "FLD_PRICE": "25",
             "FLD_TYPE": "alacarte"
             }
             ]
             }
             
             
         """.trimIndent()

            TvSearch1(jsonString)

        }
    }
}


@SuppressLint("SuspiciousIndentation", "LongLogTag")
@Composable
fun TvSearch1(jsonString: String){

    Log.e("TvSearch1","TvSearch1 is coming")

    val selectedIndicesState = remember { mutableStateOf(setOf<Int>()) }
    val selectedIndices1State = remember { mutableStateOf(setOf<Int>()) }


    var selectedIndices by selectedIndicesState
    var selectedIndices1 by selectedIndices1State



    var showDialog by remember { mutableStateOf(false) }
    var showbouquetDialog by remember { mutableStateOf(false) }

    var showalocateDialog by remember { mutableStateOf(false) }


    val context= LocalContext.current


    var scandialog by remember { mutableStateOf(false) }

    var isfocused by remember{mutableStateOf(false)}
    var focusreq=remember { FocusRequester() }





    val bockettotalCount = selectedIndices.size
    val allocatetotalCount=selectedIndices1.size


    var isTimerStarted by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableStateOf(179) }







val response= Gson().fromJson<Purchase>(jsonString, Purchase::class.java)


    val bouquetPlans = response.bouquetDetails

    val alacartePlans= response.alacarteDetails











// For bouquet
    val bouckedcardprice = selectedIndices.map { index ->
        bouquetPlans.getOrNull(index)?.fldPrice ?: ""
    }

// For alacarte
    val alocatecardprice = selectedIndices1.map { index ->
        alacartePlans.getOrNull(index)?.fldPrice ?: ""
    }


    val Boucketselectedchannel=  selectedIndices.map {index->
        bouquetPlans.getOrNull(index)?.fldProductName?:""
    }

    val alocateselectedchannel=  selectedIndices1.map{index->
        alacartePlans.getOrNull(index)?.fldProductName?:""
    }

    val BoucketselectedPlanID=  selectedIndices.map {index->
        bouquetPlans.getOrNull(index)?.fldProductId?:""
    }

    val alocateselectedcPlanID=  selectedIndices1.map{index->
        alacartePlans.getOrNull(index)?.fldProductId?:""
}

    val userid="52860"


    val totalPrice1 = selectedIndices.sumOf {
        bouquetPlans.getOrNull(it)?.fldPrice?.replace("₹", "")?.toIntOrNull() ?: 0
    } + selectedIndices1.sumOf { alacartePlans.getOrNull(it)?.fldPrice?.replace("₹", "")?.toIntOrNull() ?: 0}



    val selectedplanid = (BoucketselectedPlanID + alocateselectedcPlanID).joinToString(",")



    LaunchedEffect(bouquetPlans) {
        if (!bouquetPlans.isNullOrEmpty()){
            focusreq.requestFocus()
        }
    }







    var showProgress by remember { mutableStateOf(true) }
    val expandedStates = remember { mutableStateMapOf<Int, Boolean>() }
    val alocateexpandedStates = remember { mutableStateMapOf<Int, Boolean>() }





//    val mywalletamount = channelResponse2.value?.walletamount?.toInt() ?: 0
//    val apirequiredamount=channelResponse11.value?.ActualAmount?.toDouble()?.toInt() ?:0


    val mywalletamount=1000

    val requiredAmount = (totalPrice1 - mywalletamount).coerceAtLeast(0)
    var showdialogconfirm = remember { mutableStateOf(false) }









    LaunchedEffect(Unit) {
        delay(1000)
        showProgress = false
    }

    Surface(onClick = {}, onLongClick = {}){
        Column(Modifier.background(colorResource(id= R.color.KNET_DARKBLUE))) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(focusreq)
                    .weight(1f)
            )
            {
                Column(
                    modifier = Modifier
                        .width(455.dp)
                        .fillMaxHeight()
                        .background(colorResource(id = R.color.KNET_DARKBLUE))
                        .then(if (showDialog) Modifier.blur(10.dp) else if (scandialog) Modifier.blur(10.dp) else Modifier)
                )
                {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    )


                    {
                        Text(
                            text = "Bouquet",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colorResource(R.color.KNET_LIGHTBLUE),

                            )
                    }

                    Spacer(modifier = Modifier.height(8.dp))


                    if (bouquetPlans==null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }

                    } else if (!bouquetPlans.isEmpty() && response.status == "0") {
                        LazyColumn(
                            modifier = Modifier
                                .height(200.dp)
                                .weight(1f)
                        )
                        {
                            items(bouquetPlans.size) { index ->
                                val isSelected = selectedIndices.contains(index)
                                val Boucket = bouquetPlans[index]
//                            val focusRequester= FocusRequester
                                var requester = remember { FocusRequester() }
                                androidx.tv.material3.Card(
                                    modifier = Modifier
                                        .padding(30.dp, 10.dp, 35.dp, 10.dp)
                                        .width(400.dp),
                                    onClick = {
                                        expandedStates[index] = true

                                    },
                                    colors = CardDefaults.colors(
                                        containerColor = if (isSelected) colorResource(id = R.color.KNET_PURPLE) else colorResource(
                                            id = R.color.KNET_LIGHTBLUE
                                        ),
                                        focusedContainerColor = if (isfocused) colorResource(R.color.KNET_LIGHTBLUE) else Color.LightGray
                                    ),
                                    border = CardDefaults.border(
                                        focusedBorder = Border(
                                            border = BorderStroke(
                                                width = 2.dp,
                                                color = Color.White
                                            )
                                        )
                                    )

                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.Absolute.SpaceAround
                                    )
                                    {
                                        Checkbox(
                                            checked = isSelected,
                                            colors = CheckboxDefaults.colors(colorResource(id = R.color.KNET_PURPLE)),
                                            onCheckedChange = null
                                        )

//                                    Image(
//                                        painter = rememberAsyncImagePainter(Boucket.fldProductId),
////                                                    painter = objFavoIMGS.readImage(channel.ChannelIcon!!),
//                                        contentDescription = "Channel Icon",
//                                        modifier = Modifier
//                                            .size(60.dp),
//                                    )

                                        Text(
                                            text = Boucket.fldProductName,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(5.dp),
                                            color = Color.White
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {

                                            Box() {
                                                val isExpanded = expandedStates[index] == true
                                                Text(
                                                    text = "₹${Boucket.fldPrice}",
                                                    color = Color.White,
                                                    modifier = Modifier.clickable {
                                                        expandedStates[index] = true
                                                    })
                                                DropdownMenu(
                                                    expanded = isExpanded,
                                                    modifier = Modifier
                                                        .focusRequester(requester)
                                                        .background(Color.White),

                                                    onDismissRequest = {
                                                        expandedStates[index] = false
                                                    }
                                                ) {

                                                    if (isSelected) {
                                                        CustomDropdownItem(text = "unselect",
                                                            icon = painterResource(id = R.drawable.unselect),
                                                            onClick =
                                                            {
                                                                expandedStates[index] = false
                                                                selectedIndices =
                                                                    selectedIndices - index
                                                                Log.d(
                                                                    "selectedIndices",
                                                                    "After unselect: $selectedIndices"
                                                                )


                                                            })
                                                    } else {
                                                        CustomDropdownItem(text = "select",
                                                            icon = painterResource(id = R.drawable.select),
                                                            onClick =
                                                            {
                                                                expandedStates[index] = false
                                                                selectedIndices =
                                                                    selectedIndices + index
                                                                Log.d(
                                                                    "selectedIndices",
                                                                    "After select: $selectedIndices"
                                                                )

                                                            }
                                                        )

                                                    }





                                                    CustomDropdownItem(text = "visible channel list",
                                                        icon = painterResource(id = R.drawable.eye),
                                                        onClick =
                                                        {
                                                            expandedStates[index] = false
                                                            showbouquetDialog = true

                                                        }
                                                    )


                                                }

                                            }
                                        }


                                    }
                                }
                            }


                        }

                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No Data is Found",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge
                            )

                        }

                    }

                }

                Spacer(modifier = Modifier.width(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(2.dp)
                        .background(Color.Gray)
                )


                Column(
                    modifier = Modifier
                        .width(455.dp)
                        .fillMaxHeight()
                        .background(colorResource(id = R.color.KNET_DARKBLUE))
                        .then(if (showDialog) Modifier.blur(10.dp) else if (scandialog) Modifier.blur(10.dp) else Modifier)
                ) {
                    Text(
                        text = "Alocate",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorResource(R.color.KNET_BLUE)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (alacartePlans.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (!alacartePlans.isNullOrEmpty() && response.status == "0") {
                        LazyColumn(
                            modifier = Modifier
                                .height(200.dp)
                                .weight(1f)

                        )
                        {
                            items(alacartePlans.size) { index ->
                                val Alacarte = alacartePlans[index]
//                                val channelIcon = Alacarte.channels?.firstOrNull()?.channelIcon

                                var isSelected1 = selectedIndices1.contains(index)
//                           var requester =remember { FocusRequester() }
                                androidx.tv.material3.Card(
                                    modifier = Modifier
                                        .padding(30.dp, 10.dp, 35.dp, 10.dp)
                                        .width(400.dp),
                                    onClick = {
                                        selectedIndices1 =
                                            if (isSelected1) selectedIndices1 - index else selectedIndices1 + index
                                    },

                                    border = CardDefaults.border(
                                        focusedBorder = Border(
                                            border = BorderStroke(
                                                width = 2.dp,
                                                color = Color.White
                                            )
                                        )
                                    ),
                                    colors = CardDefaults.colors(
                                        containerColor = if (isSelected1) colorResource(id = R.color.KNET_PURPLE) else colorResource(
                                            id = R.color.KNET_LIGHTBLUE
                                        ),
                                        focusedContainerColor = if (isfocused) colorResource(R.color.KNET_LIGHTBLUE) else Color.LightGray
                                    )


                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        Checkbox(
                                            checked = isSelected1,
                                            colors = CheckboxDefaults.colors(colorResource(id = R.color.KNET_PURPLE)),
                                            onCheckedChange = {
                                                selectedIndices1 =
                                                    if (isSelected1) selectedIndices1 - index else selectedIndices1 + index
                                            }
                                        )

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Image(
                                            painter = rememberAsyncImagePainter(R.drawable.sun),
                                            contentDescription = "alacarte icon",
                                            modifier = Modifier
                                                .size(30.dp)
                                        )

//                                    Log.d("channel", channelIcon.toString())

                                        Text(
                                            text = Alacarte.fldProductName,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(5.dp),
                                            color = Color.White
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {

                                            Box() {
                                                val isExpanded = alocateexpandedStates[index] == true
                                                Text(
                                                    text = "₹${Alacarte.fldPrice}",
                                                    textAlign = TextAlign.Center,
                                                    color = Color.White,
                                                    modifier = Modifier.clickable {
                                                        alocateexpandedStates[index] = true
                                                    }
                                                )

                                            }
                                        }
                                    }
                                }


                            }

                        }

                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No Data is Found",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge
                            )

                        }

                    }
                }

            }


            Column(
                Modifier
                    .fillMaxWidth()
                    .height(65.dp)
                    .background(Color.LightGray)
                    .then(if (showDialog) Modifier.blur(10.dp) else if (scandialog) Modifier.blur(10.dp) else Modifier),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Selected :",
                        modifier = Modifier
                            .background(Color.LightGray),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.width(15.dp))
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "Bouquet :$bockettotalCount",
                            modifier = Modifier
                                .background(Color.LightGray),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Black
                        )
                        Text(
                            text = "Alacarte :$allocatetotalCount",
                            modifier = Modifier
                                .background(Color.LightGray),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .width(2.dp)
                            .background(Color.Black)
                    )
                    Spacer(modifier = Modifier.width(15.dp))

                    Text(
                        text = "Total Price: ₹$totalPrice1",
                        modifier = Modifier
                            .background(Color.LightGray),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.width(25.dp))





                    Button(
                        onClick = {
                            showDialog = true

                                  },
                        colors = ButtonDefaults.colors(
                            containerColor = colorResource(id = R.color.KNET_LIGHTBLUE),
                            focusedContainerColor = colorResource(id = R.color.KNET_PURPLE),
                            pressedContainerColor = colorResource(id = R.color.KNET_LIGHTBLUE),
                            disabledContentColor = colorResource(id = R.color.KNET_PURPLE),

                            ),

                        enabled = selectedIndices.isNotEmpty() || selectedIndices1.isNotEmpty()


                    ) {
                        Text(
                            text = "CheckOut",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Black
                        )
                    }


                }
            }
        }
        if(showDialog){

            CustomCardDialogWithCards(title = "Selected Bouquet / Alocate info", Boucketheader = "Bouquet", totalprice = "Total Price:₹${totalPrice1}",
                onConfirm = {
                    scandialog=true
                    showDialog=false
                    isTimerStarted=true
                    secondsLeft=179

                            },
                onDismiss = {showDialog=false
                },

                Boucketchannel = Boucketselectedchannel, Alocateheader = "Alocate", AlocateIems =alocateselectedchannel, BouncketCount = bockettotalCount,
                AlocateCount = allocatetotalCount, bouckedcardprice = bouckedcardprice,Alocatecardprice=alocatecardprice, selectedIndicesState = selectedIndicesState, selectedIndices1State = selectedIndices1State,  CurrentBalence = "CurrentBalence:$mywalletamount", Reqiuiredamount = "Reqiuiredamount:$requiredAmount", apitotalprice = totalPrice1,

                ondelete = {


                }, Boucketplan = BoucketselectedPlanID, AlocatePlanID = alocateselectedcPlanID, bouqetplans = bouquetPlans, alcateplandata = alacartePlans, userid = userid
                , walletAmount = mywalletamount   )
        }

        if(scandialog){
            LaunchedEffect(scandialog) {
                if (scandialog) {
                    while (secondsLeft > 0) {
                        delay(1000)
                        secondsLeft--
                    }
                }
            }
            ScanAlertDialog(title = "Scan & Pay",
                R.drawable.qrcode,
                textqrcode = "Scan & pay from Below QR",
                onHome = {
                    val activity = context as? Activity
                    val intent = Intent(context, HomeActivity::class.java)
                    context.startActivity(intent)
                    activity!!.finish()

                },
                onDismiss = {
                    showDialog = false
                    scandialog = false
                },
                channelagain = "Cancel",
                onchannel = {
                    val activity = context as? Activity
                    val intent = Intent(context, MainActivity::class.java)
                    context.startActivity(intent)
                    activity!!.finish()
                    scandialog = false
                },
                secondsLeft = secondsLeft,

            )

        }


/*        if(showbouquetDialog){
            bouquetdialog(title = "Channels Of "+ selectedPlans!!.planName  , onDismiss = {showbouquetDialog=false}, onConfirm = {},)

        }


        if(showalocateDialog){
//            bouquetdialog(title = "Selected alacarte Channel info", onDismiss = {showalocateDialog=false}, onConfirm = {}, channeldetails = aloquet)
//            alocatedialog(title = "Selected alacarte Channel info", onDismiss = {showalocateDialog=false}, onConfirm = {}, channeldetails = aloquet)

        }*/



    }
}





@Composable
fun CustomDropdownItem(
    text: String,
    icon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val purple=   colorResource(id= R.color.KNET_PURPLE)

    val bgColor = if (isFocused) purple else Color.White
    val textColor = if (isFocused) Color.White else Color.Black
    val iconTint = if (isFocused) Color.Black else Color.Gray

    DropdownMenuItem(
        text = { Text(text, color = textColor) },
        leadingIcon = {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        },
        onClick = onClick,
        modifier = modifier
            .background(bgColor)
            .padding(horizontal = 8.dp),
        interactionSource = interactionSource,
        contentPadding = PaddingValues(4.dp)
    )
}






@Composable
fun CustomCardDialogWithCards(
    title: String,
    Boucketheader: String,
    Boucketchannel: List<String>,
    Alocateheader: String,
    AlocateIems: List<String>,
    BouncketCount: Int,
    AlocateCount: Int,
    totalprice: String,
    apitotalprice:  Int,
    CurrentBalence: String,
    Reqiuiredamount: String,
    bouckedcardprice: List<String>,
    Alocatecardprice: List<String>,
    selectedIndicesState: MutableState<Set<Int>>,
    selectedIndices1State: MutableState<Set<Int>>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    ondelete:()-> Unit,
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
    Boucketplan: List<String>,
    AlocatePlanID: List<String>,
    bouqetplans:List<BouquetDetail>,
    alcateplandata:List<AlacarteDetail>,
    userid: String,
    walletAmount: Int


) {
    val boucketListState = rememberLazyListState()
    val alocateListState = rememberLazyListState()


    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface (
            modifier = Modifier.width(800.dp).background(Color.Transparent), colors = SurfaceDefaults.colors(
                Color.Transparent)
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = colorResource(id = R.color.KNET_LIGHTBLUE)),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.heightIn(min = 350.dp, max = 500.dp).fillMaxWidth()
            )
            {
                Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            Text(
                                text = Boucketheader,
                                textDecoration = TextDecoration.Underline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            if (
                                Boucketchannel.isEmpty()) {

                                Box(
                                    modifier = Modifier.fillMaxSize().weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No Boucket channel  is selected",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                }

                            }



                            else {
                                LazyColumn(
                                    state = boucketListState,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(Boucketchannel.size) { channel ->
                                        var expanded by remember { mutableStateOf(false) }
                                        androidx.tv.material3.Card(
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .fillMaxWidth(), onClick = { expanded = true },

                                            colors = CardDefaults.colors(
                                                containerColor = colorResource(id = R.color.KNET_WHITE),
                                                focusedContainerColor = colorResource(id = R.color.KNET_PURPLE),
                                                pressedContainerColor = colorResource(id = R.color.KNET_LIGHTBLUE),
//                                            disabledContentColor = colorResource(id = R.color.KNET_PURPLE)
                                            ),

                                            border = CardDefaults.border(
                                                focusedBorder = Border(
                                                    border = BorderStroke(
                                                        width = 2.dp,
                                                        color = Color.White
                                                    )
                                                )
                                            )


                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.sun),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(40.dp)
                                                )

                                                AutoResizeText(
                                                    text = Boucketchannel[channel],
                                                    maxLines = 3,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = colorResource(id = R.color.KNET_LIGHTBLUE),
                                                    fontSizeRange = FontSizeRange(8.sp, 10.sp),
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                        .padding(horizontal = 4.dp),

                                                    )

                                                Box() {

                                                    Text(
                                                        text = "₹${bouckedcardprice[channel]}",
                                                        color = colorResource(id = R.color.KNET_LIGHTBLUE),
                                                        modifier = Modifier
                                                            .clickable { expanded = true }
                                                    )

                                                    DropdownMenu(
                                                        expanded = expanded,
                                                        onDismissRequest = { expanded = false }, modifier = Modifier.background(colorResource(id = R.color.KNET_WHITE))
                                                    ) {
                                                        CustomDropdownItem(text = "Delete", icon = painterResource(id = android.R.drawable.ic_menu_delete),
                                                            onClick = {
                                                                val indexToRemove =
                                                                    selectedIndicesState.value.elementAt(
                                                                        channel
                                                                    )
                                                                selectedIndicesState.value =
                                                                    selectedIndicesState.value - indexToRemove

                                                                expanded = false

                                                            }
                                                        )
                                                    }
                                                }

                                            }
                                        }


                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(15.dp))
                        Box(Modifier.fillMaxHeight().width(1.dp).background(Color.Black))
                        Spacer(modifier = Modifier.width(17.dp))

                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            Text(
                                text = Alocateheader,
                                textDecoration = TextDecoration.Underline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Spacer(modifier = Modifier.height(4.dp))



                            if (AlocateIems.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize().weight(1f),
                                    contentAlignment = Alignment.Center
                                )
                                {
                                    Text(
                                        text = "No Alocate channel  is selected",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                }

                            }




                            else {
                                LazyColumn(
                                    state = alocateListState,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(AlocateIems.size) { channel ->
                                        var expanded by remember { mutableStateOf(false) }

                                        androidx.tv.material3.Card(
                                            modifier = Modifier
                                                .padding(4.dp)
                                                .fillMaxWidth(),
                                            onClick = { expanded = true },
                                            colors = CardDefaults.colors(
                                                containerColor = colorResource(id = R.color.KNET_WHITE),
                                                focusedContainerColor = colorResource(id = R.color.KNET_PURPLE),
                                                pressedContainerColor = colorResource(id = R.color.KNET_LIGHTBLUE),
                                            ),
                                            border = CardDefaults.border(
                                                focusedBorder = Border(
                                                    border = BorderStroke(
                                                        width = 2.dp,
                                                        color = Color.White
                                                    )
                                                )
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Spacer(modifier = Modifier.width(8.dp))

                                                Image(
                                                    painter = rememberAsyncImagePainter(R.drawable.sun),
                                                    contentDescription = "alacarte icon",
                                                    modifier = Modifier
                                                        .size(40.dp),
                                                )

                                                AutoResizeText(
                                                    text = AlocateIems[channel],
                                                    maxLines = 3,
                                                    color = colorResource(id = R.color.KNET_LIGHTBLUE),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontSizeRange = FontSizeRange(8.sp, 10.sp),
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .padding(horizontal = 4.dp)
                                                )


                                                Box {
                                                    Text(
                                                        text = "₹${Alocatecardprice[channel]}",
                                                        color = colorResource(id = R.color.KNET_LIGHTBLUE),
                                                        modifier = Modifier
                                                            .clickable { expanded = true }
                                                    )
                                                    DropdownMenu(
                                                        expanded = expanded,
                                                        onDismissRequest = { expanded = false },
                                                        modifier = Modifier.background(Color.White)
                                                    ) {
                                                        CustomDropdownItem(text = "Delete", icon = painterResource(id = android.R.drawable.ic_menu_delete),
                                                            onClick = {
                                                                val jsonString = Gson().toJson("jsonList")
                                                                 Log.d("JsonString_Call", "API called with planio: $jsonString")

                                                                 val indexToRemove =
                                                                     selectedIndices1State.value.elementAt(
                                                                         channel
                                                                     )
                                                                 selectedIndices1State.value =
                                                                     selectedIndices1State.value - indexToRemove




                                                                expanded = false



                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }


                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Text(
                            text = "Selected Bouquet: $BouncketCount",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Selected Alocate: $AlocateCount",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    )
                    {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Transparent),
//                                .padding(horizontal = 8.dp, vertical = 10.dp),

                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
/*
//                            Text(
//                                text = totalprice,
//                                style = MaterialTheme.typography.bodyMedium,
//                                textAlign = TextAlign.Center,
//                                modifier = Modifier.padding(8.dp),
//                                color = Color.Black
//                            )
//
//                            Spacer(modifier = Modifier.height(5.dp))
//
//                            Text(
//                                    text = totalprice,
//                                    style = MaterialTheme.typography.bodyMedium,
//                                    textAlign = TextAlign.Center,
//                                    modifier = Modifier.padding(8.dp),
//                                    color = Color.Black
//                                )
//                            Spacer(modifier = Modifier.height(5.dp))
//
//                                Text(
//                                    text = totalprice,
//                                    style = MaterialTheme.typography.bodyMedium,
//                                    textAlign = TextAlign.Center,
//                                    modifier = Modifier.padding(8.dp),
//                                    color = Color.Black
//                                )
*/



                            Column (verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.Start) {


                                Spacer(modifier = Modifier.height(2.dp))


                                Text(
                                    text = CurrentBalence,
                                    modifier = Modifier
                                        .background(Color.LightGray),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.Black
                                )

                                Spacer(modifier = Modifier.height(2.dp))


                                Text(
                                    text =Reqiuiredamount,
                                    modifier = Modifier
                                        .background(Color.LightGray),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.Black
                                )


                            }





                            Spacer(modifier = Modifier.width(20.dp))

                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.colors(
                                    containerColor = colorResource(R.color.KNET_LIGHTBLUE),
                                    focusedContainerColor = colorResource(R.color.KNET_PURPLE),
                                    pressedContainerColor = colorResource(R.color.KNET_LIGHTBLUE),
                                    disabledContainerColor = colorResource(R.color.KNET_PURPLE),
                                )
                            ) {
                                Text(
                                    dismissText,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Button(
                                onClick = onConfirm,
                                colors = ButtonDefaults.colors(
                                    containerColor = colorResource(R.color.KNET_LIGHTBLUE),
                                    focusedContainerColor = colorResource(R.color.KNET_PURPLE),
                                    pressedContainerColor = colorResource(R.color.KNET_LIGHTBLUE),
                                    disabledContainerColor = colorResource(R.color.KNET_WHITE),
                                ), enabled =Boucketchannel.isNotEmpty() || AlocateIems.isNotEmpty()
                            ) {
                                Text(
                                    confirmText,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}



@Composable
fun ScanAlertDialog(
    title: String,
    Image:Int,
    textqrcode: String,
//    Curenttime: String,
    onDismiss: () -> Unit,
    onHome:()-> Unit,
    onchannel:()->Unit,
    channelagain: String="Cancel",
    homePage: String="GO TO Home",
    secondsLeft: Int


)
{


    val minutes = secondsLeft / 60
    val seconds = secondsLeft % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    var shouldblur by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface (
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 8.dp,
            color = colorResource(id = R.color.KNET_LIGHTBLUE)
        ) {
            Column (
                modifier = Modifier.padding(24.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color =Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text(
                        text = textqrcode,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                  Image(
                   painter = painterResource(id = Image),
                       contentDescription = null,
                     modifier = Modifier
                           .size(98.dp)
                           .padding(16.dp).then(
                 if (shouldblur) Modifier.blur(10.dp) else Modifier
              )

                    )
                }
                Spacer(modifier = Modifier.height(12.dp))


                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {


                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )


                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                            onClick = onHome,
                            colors = ButtonDefaults.colors(
                                containerColor = colorResource(R.color.KNET_PURPLE),
                                focusedContainerColor = colorResource(R.color.KNET_PURPLE)
                            )
                    )
                        {
                            Text(homePage)
                        }








                }
            }
        }
    }
}









@Composable
fun AutoResizeText(
    text: String,
    fontSizeRange: FontSizeRange,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    style: TextStyle = LocalTextStyle.current,
) {
    var fontSizeValue by remember { mutableStateOf(fontSizeRange.max.value) }
    var readyToDraw by remember { mutableStateOf(false) }

    Text(
        text = text,
        color = color,
        maxLines = maxLines,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        style = style,
        fontSize = fontSizeValue.sp,
        onTextLayout = {

            if (it.didOverflowHeight && !readyToDraw) {
                val nextFontSizeValue = fontSizeValue - fontSizeRange.step.value
                if (nextFontSizeValue <= fontSizeRange.min.value) {
                    fontSizeValue = fontSizeRange.min.value
                    readyToDraw = true
                } else {
                    fontSizeValue = nextFontSizeValue
                }
            } else {
                readyToDraw = true
            }
        },
        modifier = modifier.drawWithContent { if (readyToDraw) drawContent() }
    )
}

data class FontSizeRange(
    val min: TextUnit,
    val max: TextUnit,
    val step: TextUnit = DEFAULT_TEXT_STEP,
) {
    init {
        require(min < max) { "min should be less than max, $this" }
        require(step.value > 0) { "step should be greater than 0, $this" }
    }

    companion object {
        private val DEFAULT_TEXT_STEP = 1.sp
    }
}




