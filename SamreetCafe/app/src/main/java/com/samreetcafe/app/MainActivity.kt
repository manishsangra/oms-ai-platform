package com.samreetcafe.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.samreetcafe.app.ui.screens.MainScreen
import com.samreetcafe.app.ui.theme.SamreetCafeTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SamreetCafeTheme {
                MainScreen()
            }
        }
    }
}