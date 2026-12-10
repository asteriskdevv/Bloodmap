package io.github.asteriskdevv.bloodmap.helpers

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.activities.MainActivity
import io.github.asteriskdevv.bloodmap.activities.MapActivity
import io.github.asteriskdevv.bloodmap.activities.MyAccountActivity
import io.github.asteriskdevv.bloodmap.activities.PendingApplicationsActivity
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.enums.Role
import kotlinx.coroutines.launch
import kotlin.enums.enumEntries
import kotlin.reflect.KClass

@Composable
fun DisplayLogo() {
    Text(
        text = "Bloodmap",
        modifier = Modifier,
        fontSize = 32.sp,
        fontWeight = FontWeight(500),
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
fun textFieldEmail(field: TextFieldState, errorMessage: String?) : String {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(
            state = field,
            placeholder = { Text(text = "Email address") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor =
                    if(errorMessage == null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                unfocusedBorderColor =
                    if(errorMessage == null) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.error
            )
        )
    }
    Text(
        text = errorMessage ?: "Email is invalid",
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.visible(errorMessage != null),
        textAlign = TextAlign.Center
    )
    return field.text.toString()
}

@Composable
fun textFieldPassword(field: TextFieldState, placeholder: String, errorMessage: String?) : String {
    var showPassword by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BasicSecureTextField(
            state = field,
            textObfuscationMode =
                if(showPassword) TextObfuscationMode.Visible
                else TextObfuscationMode.RevealLastTyped,
            interactionSource = interactionSource,
            modifier = Modifier.fillMaxWidth(),
            decorator = { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = field.text.toString(),
                    innerTextField = innerTextField,
                    enabled = true,
                    singleLine = true,
                    visualTransformation = VisualTransformation.None,
                    interactionSource = interactionSource,
                    placeholder = { Text(text = placeholder) },
                    trailingIcon = { VisibilityBtn(showPassword) { showPassword = !showPassword } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor =
                            if(errorMessage == null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error,
                        unfocusedBorderColor =
                            if(errorMessage == null) MaterialTheme.colorScheme.outline
                            else MaterialTheme.colorScheme.error
                    )
                )
            },
        )
    }
    Text(
        text = errorMessage ?: "Password is invalid",
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.visible(errorMessage != null),
        textAlign = TextAlign.Center
    )
    return field.text.toString()
}

@Composable
fun textFieldName(field: TextFieldState, errorMessage: String?) : String {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(
            state = field,
            placeholder = { Text(text = "Name") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor =
                    if(errorMessage == null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                unfocusedBorderColor =
                    if(errorMessage == null) MaterialTheme.colorScheme.outline
                    else MaterialTheme.colorScheme.error
            )
        )
    }
    Text(
        text = errorMessage ?: "Name is invalid",
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.visible(errorMessage != null),
        textAlign = TextAlign.Center
    )
    return field.text.toString()
}

@Composable
fun VisibilityBtn(visibility: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = { onClick() },
        content = { Image(painter =
            if(visibility) painterResource(R.drawable.password_visibility_on)
            else painterResource(R.drawable.password_visibility_off),
            contentDescription = "password visibility button"
        ) }
    )
}

@Composable
fun MenuDrawer(
    activity: KClass<out Activity>,
    drawerState: DrawerState,
    role: Role,
    onMenuBtnClick: () -> Unit,
    onViewMenuBtnClick: () -> Unit,
    onMyAccountClick: () -> Unit,
    onHomeClick: () -> Unit,
    onApplicationsClick: () -> Unit,
    onMapClick: () -> Unit,
    onSignOutClick: () -> Unit,
    content: @Composable () -> Unit
) {
    DismissibleNavigationDrawer(
        drawerContent = {
            DismissibleDrawerSheet(
                drawerShape = RoundedCornerShape(10.dp),
                modifier = Modifier.border(BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.outline)),
                    shape = RoundedCornerShape(10.dp))
            ) {
                MenuButton(
                    drawerState = drawerState,
                    onClick = { onMenuBtnClick() }
                )
                NavigationDrawerItem(
                    label = { Text("My account") },
                    modifier = Modifier.padding(vertical = 5.dp),
                    selected = activity == MyAccountActivity::class,
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    onClick = { onMyAccountClick() }
                )
                NavigationDrawerItem(
                    label = { Text("Home") },
                    modifier = Modifier.padding(vertical = 5.dp),
                    selected = activity == MainActivity::class,
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    onClick = { onHomeClick() }
                )
                if(role == Role.ADMIN) {
                    NavigationDrawerItem(
                        label = { Text("Pending applications") },
                        modifier = Modifier.padding(vertical = 5.dp),
                        selected = activity == PendingApplicationsActivity::class,
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        onClick = { onApplicationsClick() }
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 5.dp, horizontal = 15.dp))
                NavigationDrawerItem(
                    label = { Text("Map") },
                    modifier = Modifier.padding(vertical = 5.dp),
                    selected = activity == MapActivity::class,
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    onClick = { onMapClick() }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 5.dp, horizontal = 15.dp))
                NavigationDrawerItem(
                    label = { Text("Sign out") },
                    modifier = Modifier.padding(vertical = 5.dp),
                    selected = false,
                    onClick = { onSignOutClick() }
                )
            }
        },
        drawerState = drawerState,
        gesturesEnabled = false
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
            ViewMenuButton(
                drawerState = drawerState,
                onClick = { onViewMenuBtnClick() }
            )
        }

    }
}

@Composable
fun MenuButton(drawerState: DrawerState, onClick: () -> Unit) {
    val state: Boolean = if(drawerState.targetValue == DrawerValue.Open) true else false
    IconButton(
        onClick = { onClick() },
        modifier = Modifier.visible(state)
    ) {
        Image(
            painter = painterResource(R.drawable.menu_btn),
            contentDescription = "Menu button"
        )
    }
}

@Composable
fun ViewMenuButton(drawerState: DrawerState, onClick: () -> Unit) {
    val state: Boolean = if(drawerState.targetValue != DrawerValue.Open) true else false
    IconButton(
        onClick = { onClick() },
        modifier = Modifier.visible(state)
    ) {
        Image(
            painter = painterResource(R.drawable.menu_btn),
            contentDescription = "Menu button"
        )
    }
}

@Composable
fun DisplayLoading(modifier: Modifier = Modifier.fillMaxSize()) {
    Box(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.15f))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { change -> change.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun DisplayRows(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier
                .weight(1f)
                .padding(start = 15.dp),
            textAlign = TextAlign.Start,
            fontSize = fontSize
        )
        Text(
            text = value,
            modifier = Modifier
                .weight(1f)
                .padding(end = 15.dp),
            textAlign = TextAlign.End,
            fontSize = fontSize
        )
    }
}

@Composable
fun LabelledBtn(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fontSize: TextUnit = 12.sp,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = { onClick() },
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ),
        border = BorderStroke(1.dp,
            SolidColor(MaterialTheme.colorScheme.primary)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth().buttonModifiers()
            .padding(top = 15.dp),
        enabled = enabled
    ) {
        Text(
            text = label,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary,
            fontSize = fontSize
        )
    }
}

@Composable
fun LabelledWeightBtn(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = { onClick() },
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ),
        border = BorderStroke(1.dp,
            SolidColor(MaterialTheme.colorScheme.primary)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth().buttonModifiers()
            .padding(top = 15.dp)
    ) {
        Text(label, textAlign = TextAlign.Center, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogDropdownMenu(
    modifier: Modifier,
    textFieldState: TextFieldState,
    content: @Composable (onItemSelected: () -> Unit) -> Unit
) {
    var dropdownState by remember { mutableStateOf<Boolean>(false) }

    ExposedDropdownMenuBox(
        modifier = modifier.padding(end = 15.dp),
        expanded = dropdownState,
        onExpandedChange = { isClicked -> dropdownState = isClicked }
    ) {
        TextField(
            state = textFieldState,
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            readOnly = true,
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
        ExposedDropdownMenu(
            expanded = dropdownState,
            onDismissRequest = { dropdownState = false },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            content { dropdownState = false }
        }
    }
}

@Composable
inline fun <reified T: Enum<T>>DialogDropdownItems(
    selected: T,
    textFieldState: TextFieldState,
    crossinline onItemSelected: (T) -> Unit,
) {
    val candidates = enumEntries<T>().filterNot {
        if(T::class == DonationStatus::class) it == selected || it == DonationStatus.PENDING
        else it == selected
    }

    for(candidate in candidates) {
        DropdownMenuItem(
            text = { Text(candidate.toString()) },
            onClick = {
                textFieldState.setTextAndPlaceCursorAtEnd(candidate.toString())
                onItemSelected(candidate)
            }
        )
    }
}

@Composable
fun GoBackButton(onClick: () -> Unit) {
    IconButton(
        onClick = { onClick() }
    ) {
        Image(
            painter = painterResource(R.drawable.go_back_button),
            contentDescription = "Go to previous activity"
        )
    }
}