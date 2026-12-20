package com.hfut.schedule.ui.screen.home.search.function.my.supabase

import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.hfut.schedule.R
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.nav.destination.SupabaseDestination
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.component.text.ScrollText
import com.xah.navigation.util.LocalNavController

@Composable
fun Supabase() {
//    val jwt by DataStoreManager.supabaseJwt.collectAsState(initial = EMPTY_STRING)
//    val refreshToken by DataStoreManager.supabaseRefreshToken.collectAsState(initial = EMPTY_STRING)
//    val scope = rememberCoroutineScope()
//    var loading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val navController = LocalNavController.current

    TransplantListItem(
        headlineContent = { ScrollText(text = stringResource(R.string.navigation_label_supabase)) },
        leadingContent = {
//            if(loading) {
//                LoadingIcon()
//            } else {
                Icon(painterResource(id = R.drawable.cloud), contentDescription = EMPTY_STRING)
//            }
        },
        /*
        trailingContent = {
            SharedContainer(
                key = SupabaseLoginDestination.key,
                shape = CircleShape,
                containerColor = IconButtonDefaults.filledTonalIconButtonColors().containerColor
            ) {
                QuickButtonForSearchScreen(
                    onClick = {
                        navController.push(SupabaseLoginDestination)
                    },
                    shape = NoneRoundShape
                ) {
                    Icon(
                        painterResource(R.drawable.refresh),
                        null
                    )
                }
            }
        },
         */
        modifier = Modifier.clickable {
            navController.push(SupabaseDestination)
//           scope.launch {
//               loading = true
//               loginSupabaseWithCheck(jwt,refreshToken,vm,context)
//               loading = false
//           }
        }
    )
}
