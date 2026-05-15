package com.example.rakthaseva

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener {

                if (it.isSuccessful) {

                    val token = it.result
                    println("FCM TOKEN: $token")
                }
            }

        setContent {
            RaktaSevaApp()
        }
    }
}

@Composable
fun RaktaSevaApp() {

    var donorList by remember {
        mutableStateOf(listOf<Donor>())
    }

    var requestList by remember {
        mutableStateOf(listOf<BloodRequest>())
    }

    var searchBloodGroup by remember {
        mutableStateOf("")
    }

    val db = Firebase.firestore
    val context = LocalContext.current

    LaunchedEffect(Unit) {

        db.collection("donors")
            .get()
            .addOnSuccessListener { result ->

                donorList = result.documents.mapNotNull {
                    it.toObject(Donor::class.java)
                }
            }

        db.collection("requests")
            .get()
            .addOnSuccessListener { result ->

                requestList = result.documents.mapNotNull {
                    it.toObject(BloodRequest::class.java)
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFD32F2F)
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "🩸 RaktaSeva Connect",
                    fontSize = 30.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Connecting Blood Donors & Patients",
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        DonorRegistrationForm { donor ->

            db.collection("donors")
                .add(donor)
                .addOnSuccessListener {

                    Toast.makeText(
                        context,
                        "Donor Registered",
                        Toast.LENGTH_SHORT
                    ).show()

                    donorList = donorList + donor
                }
        }

        Spacer(modifier = Modifier.height(30.dp))

        BloodRequestForm { request ->

            db.collection("requests")
                .add(request)
                .addOnSuccessListener {

                    Toast.makeText(
                        context,
                        "Blood Request Added",
                        Toast.LENGTH_SHORT
                    ).show()

                    requestList = requestList + request
                }
        }

        Spacer(modifier = Modifier.height(30.dp))

        SectionTitle("Search Donors")

        OutlinedTextField(
            value = searchBloodGroup,
            onValueChange = { searchBloodGroup = it },
            label = { Text("Search by Blood Group") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        SectionTitle("Registered Donors")

        val filteredDonors = donorList.filter {

            if (searchBloodGroup.isBlank()) {

                true

            } else {

                it.bloodGroup.contains(
                    searchBloodGroup,
                    ignoreCase = true
                )
            }
        }

        filteredDonors.forEach { donor ->

            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = donor.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(text = "Blood Group: ${donor.bloodGroup}")
                    Text(text = "Phone: ${donor.phone}")
                    Text(text = "Location: ${donor.location}")
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        SectionTitle("Emergency Blood Requests")

        requestList.forEach { request ->

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = request.patientName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(text = "Required Blood: ${request.bloodGroup}")
                    Text(text = "Hospital: ${request.hospitalName}")
                    Text(text = "Location: ${request.location}")

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Matching Donors",
                        color = Color(0xFFD32F2F),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val matchingDonors = donorList.filter {

                        it.bloodGroup.trim()
                            .equals(
                                request.bloodGroup.trim(),
                                ignoreCase = true
                            )
                    }

                    if (matchingDonors.isEmpty()) {

                        Text(text = "No matching donors found")

                    } else {

                        matchingDonors.forEach { donor ->

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFFEBEE)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {

                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {

                                    Text(
                                        text = donor.name,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(text = "Phone: ${donor.phone}")
                                    Text(text = "Location: ${donor.location}")
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun SectionTitle(title: String) {

    Text(
        text = title,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFD32F2F)
    )

    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
fun DonorRegistrationForm(
    onRegister: (Donor) -> Unit
) {

    var name by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(18.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            SectionTitle("Donor Registration")

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = bloodGroup,
                onValueChange = { bloodGroup = it },
                label = { Text("Blood Group") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {

                    val donor = Donor(
                        name,
                        bloodGroup,
                        phone,
                        location
                    )

                    onRegister(donor)

                    name = ""
                    bloodGroup = ""
                    phone = ""
                    location = ""
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F)
                ),

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Register Donor")
            }
        }
    }
}

@Composable
fun BloodRequestForm(
    onRequest: (BloodRequest) -> Unit
) {

    var patientName by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(18.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            SectionTitle("Emergency Blood Request")

            OutlinedTextField(
                value = patientName,
                onValueChange = { patientName = it },
                label = { Text("Patient Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = bloodGroup,
                onValueChange = { bloodGroup = it },
                label = { Text("Required Blood Group") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = hospitalName,
                onValueChange = { hospitalName = it },
                label = { Text("Hospital Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {

                    val request = BloodRequest(
                        patientName,
                        bloodGroup,
                        hospitalName,
                        location
                    )

                    onRequest(request)

                    patientName = ""
                    bloodGroup = ""
                    hospitalName = ""
                    location = ""
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F)
                ),

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Send Emergency Request")
            }
        }
    }
}