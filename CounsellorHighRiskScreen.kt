/*
* Author: Lee Pei Qi
* Counsellor menu: High_risk Students page (alerts and trend report)
*/
package com.example.mindspark.counsellor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

//Route name of this page, used by the counsellor NavHost
const val ROUTE_HIGH_RISK = "c_high_risk"

//Colors used on this page
private val RiskRed = Color(0xFFD32F2F)
private val RiskCardBg = Color(0xFFFFF5F5)
private val RiskStripBg = Color(0xFFFFE3E3)
private val RiskTagBg = Color(0xFFF4A3A3)
private val ChartLine = Color(0xFFE5254B)
private val ChartBg = Color(0xFFF3FAFA)
private val InfoBoxBg = Color(0xFFF1F1F1)
private val ButtonGrey = Color(0xFFD9D9D9)
private val ReportTeal = Color(0xFF1E9BAA)

/**
 * Student Wellbeing Monitor.
 * Lists students whose stress assessments are high risk (>=8/10) so the counsellor
 * can send a priority meeting invite or look at their 7-day trend
 */
@Composable
fun CounsellorHighRiskScreen(onBack: (() -> Unit)? = null){
    //The student whose trend dialog is open (null = dialog closed)
    var selectedStudent by remember { mutableStateOf<FlaggedStudent?>(null) }
    //Ids of students who already received an invite
    var invitedIds by remember { mutableStateOf(setOf<String>()) }

    //Load the flagged students from Supabase every time this page opens
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }
    LaunchedEffect(reloadKey){
        loading = true
        error = null
        try{
            CounsellorRiskRepository.load()
        }catch (e: Exception){
            error = e.message ?: "Could not load data"
        }
        loading = false
    }
    val students = CounsellorRiskRepository.flaggedStudents

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFC6EEE8), Color(0xFFE3F6F5))))
    ){
        //Top bar: back arrow on the left, title in the middle
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp,vertical = 12.dp),
            contentAlignment = Alignment.Center
        ){
            //Back arrow only when a back action is given (this page is a bottom-bar tab, so usually non)
            if(onBack != null){
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ){
                    Icon(Icons.AutoMirrored.Filled.ArrowBack,contentDescription = "Back")
                }
            }

            Text(
                text = "Student Wellbeing Monitor",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp,vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ){
            //Notice box
            item{
                Text(
                    text = "Data Access Control: Showing authorized student stress assessments" +
                            " (>=8/10) and flagged mood report for early crisis intervention.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth()
                        .background(InfoBoxBg, RoundedCornerShape(12.dp))
                        .padding(12.dp)

                )
            }

            //Loading / error / empty states
            if(loading) {
                //Still loading: show a spinner only
                item {
                    Box(
                        Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ReportTeal)
                    }
                }
            }else if(error != null){
                //Loading failed: show the reason and a Retry button
                item{
                    Column(
                        Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ){
                        Text(
                            text = "Could not load data: $error",
                            color = RiskRed,
                            fontSize = 12.sp
                        )
                        TextButton(onClick = { reloadKey++ }){ Text("Retry")}
                    }
                }
            }else if(students.isEmpty()){
                item{
                    Text(
                        text = "No high-risk students right now.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    )
                }
            }

            items(students, key = {it.userId}) { student ->
                FlaggedStudentCard(
                    student = student,
                    invited = student.userId in invitedIds,
                    onSendInvite = {
                        //TODO: save the priority invite to Supabase (consultation table)
                        invitedIds = invitedIds + student.userId
                    },
                    onViewTrend = { selectedStudent = student }
                )

            }
        }
    }
    //Trend report dialog
    selectedStudent?.let { student ->
        TrendReportDialog(student = student, onClose = { selectedStudent = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class) //Surface(onClick) on some Material3 versions
@Composable
private fun FlaggedStudentCard(
    student: FlaggedStudent,
    invited: Boolean,
    onSendInvite: () -> Unit,
    onViewTrend: () -> Unit
){
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RiskCardBg),
        border = BorderStroke(1.dp, RiskRed.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(6.dp)
    ){
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ){
            //Name, id, date on the left and risk tag on the right
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = student.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "(${student.displayId})",
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    }
                    Text(
                        text = student.date,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
                Text(
                    text = student.riskLabel,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = RiskRed,
                    modifier = Modifier
                        .background(RiskTagBg, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
            //Stress summary strip
            Text(
                text = student.summary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = RiskRed,
                modifier = Modifier
                    .background(RiskStripBg, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )

            //Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ){
                Surface(
                    onClick = onSendInvite,
                    enabled = !invited,
                    shape = RoundedCornerShape(8.dp),
                    color = RiskRed,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f)
                ){
                    Text(
                        text = if(invited) "Invite Sent" else "Send Priority Meet Invite",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Surface(
                    onClick = onViewTrend,
                    shape = RoundedCornerShape(8.dp),
                    color = ButtonGrey,
                    modifier = Modifier.width(88.dp)
                ){
                    Text(
                        text = "View Trend",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

//Pop-up showing 7-day stress trend and latest note
@Composable
private fun TrendReportDialog(
    student: FlaggedStudent,
    onClose: () -> Unit
){
    Dialog(onDismissRequest = onClose){
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White
        ){
            Column(
                Modifier.padding(20.dp)
                ,verticalArrangement = Arrangement.spacedBy(12.dp)
            ){
                //Title two with a close icon
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Text(
                        text = "${student.name} (${student.displayId})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(32.dp)
                            .background(Color(0xFFEDEDED),
                        RoundedCornerShape(50))
                    ){
                        Icon(Icons.Default.Close, contentDescription = "Close",modifier = Modifier.size(18.dp))
                    }

                }
                Text(
                    text = "Authorized Stress Assessment & Mood History",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )
                HorizontalDivider()

                //Chart card
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(ChartBg, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ){
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Text(
                            text = "Recent Stress Trend (1-10)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "High Risk",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = RiskRed,
                            modifier = Modifier
                                .background(RiskTagBg, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    StressTrendChart(student.scores,student.dayLabels)

                    //Latest note
                    Column(
                        Modifier.fillMaxWidth()
                            .background(InfoBoxBg, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ){
                        Text(
                            text = "LATEST AUTHORIZED MOOD & STRESS NOTE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = student.latestNote,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        onClick = onClose,
                        shape = RoundedCornerShape(10.dp),
                        color = ReportTeal,
                        modifier = Modifier.fillMaxWidth()
                    ){
                        Text(
                            text = "Close Report",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Simple line chart drawn with Canvas
 * Y-axis is 0-10, one point per assessment, day labels underneath
 */
@Composable
private fun StressTrendChart(scores: List<Int>, labels: List<String>){
    val gridColor = Color(0xFFDDE7E7)

    Column{
        Row(Modifier.height(110.dp)){
            //Y-axis numbers (10 at the top, 0 at the bottom)
            Column(
                Modifier.fillMaxHeight().padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ){
                listOf(10,8,6,4,2,0).forEach{
                    Text(
                        text = "$it",
                        fontSize = 8.sp,
                        color = Color.Gray
                    )
                }
            }

            Canvas(Modifier.weight(1f).fillMaxHeight()){
                val n = scores.size
                val stepX = size.width / n
                //Points sit in the middle of each day's slot so they line up with the labels
                fun xAt(i: Int) = stepX * i + stepX / 2
                fun yAt(v: Int) = size.height * (1f -v / 10f)

                //Horizontal grid lines at 0,2,4,6,8,10
                for(g in 0..5){
                    val y = size.height * (1f-g*2/10f)
                    drawLine(gridColor,Offset(0f,y),Offset(size.width,y),strokeWidth = 1.dp.toPx())
                }

                //Line and the pink area under it
                val line = Path()
                val area = Path()
                scores.forEachIndexed { i,v ->
                    if(i == 0){
                        line.moveTo(xAt(i),yAt(v))
                        area.moveTo(xAt(i),size.height)
                        area.lineTo(xAt(i),yAt(v))
                    }else{
                        line.lineTo(xAt(i),yAt(v))
                        area.lineTo(xAt(i),yAt(v))
                    }
                }
                area.lineTo(xAt(n-1),size.height)
                area.close()

                drawPath(area,ChartLine.copy(alpha = 0.12f))
                drawPath(line, ChartLine,style = Stroke(width = 2.dp.toPx()))
                scores.forEachIndexed {i,v ->
                    drawCircle(ChartLine, radius = 3.dp.toPx(), center = Offset(xAt(i),yAt(v)))
                }
            }
        }

        //Day labels, each one takes the same width as its slot in the chart
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp,top = 4.dp)
        ){
            labels.forEach{
                Text(
                    text = it,
                    fontSize = 8.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview
@Composable
fun CounsellorHighRiskScreenPreview(){
    CounsellorHighRiskScreen(onBack = {})
}




















