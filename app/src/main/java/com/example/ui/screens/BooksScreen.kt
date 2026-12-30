package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BookOrder
import com.example.data.CartItem
import com.example.data.CatalogBook
import com.example.data.CatalogData
import com.example.data.ExamTrack
import com.example.data.SubscriptionTier
import com.example.ui.components.DrishtiAsyncImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExamFilterRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun BooksScreen(
    selectedExam: ExamTrack,
    activePlan: SubscriptionTier,
    booksList: List<CatalogBook>,
    cartItems: List<CartItem>,
    orders: List<BookOrder>,
    onSelectExam: (ExamTrack) -> Unit,
    onSelectBook: (CatalogBook) -> Unit,
    onAddToCart: (CatalogBook) -> Unit,
    onOpenCart: () -> Unit,
    effectivePrice: (CatalogBook) -> Int,
    modifier: Modifier = Modifier
) {
    var segment by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val books = remember(selectedExam, searchQuery, booksList) {
        booksList.filter { book ->
            val examMatch = selectedExam == ExamTrack.ALL || book.examTrack == selectedExam
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                book.title.contains(q, ignoreCase = true) ||
                book.subtitle.contains(q, ignoreCase = true) ||
                book.edition.contains(q, ignoreCase = true)
            examMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = segment == 0,
                        onClick = { segment = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("books_tab_store")
                    ) {
                        Text("पुस्तक भांडार")
                    }
                    SegmentedButton(
                        selected = segment == 1,
                        onClick = { segment = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("books_tab_orders")
                    ) {
                        Text("माझ्या ऑर्डर्स (${orders.size})")
                    }
                }
            }
        }

        if (segment == 0) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("UPSC, MPSC, पोलीस, पुस्तक शोधा...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.cd_search)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("book_search_input")
                )
            }

            item {
                ExamFilterRow(
                    selectedTrack = selectedExam,
                    onSelect = onSelectExam
                )
            }

            if (activePlan == SubscriptionTier.YEARLY) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SuccessContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "वार्षिक संकल्प पास लाभ: प्रत्येक पुस्तकावर अतिरिक्त १५% सूट लागू!",
                                style = MaterialTheme.typography.labelLarge,
                                color = SuccessGreen
                            )
                        }
                    }
                }
            }

            if (cartItems.isNotEmpty()) {
                item {
                    val count = cartItems.sumOf { it.quantity }
                    val subtotal = cartItems.sumOf { it.unitPrice * it.quantity }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenCart)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ShoppingBag, null, tint = GoldBright, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "कार्टमध्ये $count पुस्तके • ₹$subtotal",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "ऑर्डर करा →",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright
                            )
                        }
                    }
                }
            }

            if (books.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Default.Search,
                            title = "पुस्तक आढळले नाही",
                            subtitle = "कृपया शोध शब्द साफ करा किंवा दुसरी परीक्षा श्रेणी निवडा."
                        )
                    }
                }
            } else {
                items(books, key = { it.id }) { book ->
                    val price = effectivePrice(book)
                    val discount = (((book.mrp - price) * 100f) / book.mrp).toInt().coerceAtLeast(0)
                    val inCartQty = cartItems.firstOrNull { it.bookId == book.id }?.quantity ?: 0L

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectBook(book) }
                            .testTag("book_card_${book.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 96.dp, height = 122.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(book.spineColorHex))
                            ) {
                                DrishtiAsyncImage(
                                    resId = book.imageRes,
                                    contentDescription = book.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                StatusPill(
                                    text = book.format.label,
                                    containerColor = NavyDeep.copy(alpha = 0.86f),
                                    contentColor = GoldBright,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(6.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = book.examTrack.shortLabel,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, null, tint = GoldBright, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(2.dp))
                                        Text(
                                            text = "${book.rating}",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${book.author} • ${book.edition}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = "₹$price",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = "₹${book.mrp}",
                                                style = MaterialTheme.typography.bodySmall,
                                                textDecoration = TextDecoration.LineThrough,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "$discount% सूट",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Button(
                                        onClick = { onAddToCart(book) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("add_book_${book.id}")
                                    ) {
                                        Text(
                                            text = if (inCartQty > 0) "जोडा ($inCartQty)" else "जोडा",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (orders.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        EmptyStateCard(
                            icon = Icons.Default.LocalShipping,
                            title = "अजून कोणतीही ऑर्डर नाही",
                            subtitle = "तुम्ही ऑर्डर केलेली पुस्तके आणि त्यांचा तपशील येथे दिसेल.",
                            ctaLabel = "पुस्तके पहा",
                            onCtaClick = { segment = 0 }
                        )
                    }
                }
            } else {
                items(orders, key = { it.id }) { order ->
                    val dateStr = order.createdAt?.toDate()?.let {
                        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(it)
                    } ?: "आत्ताच"
                    val statusMr = when (order.status) {
                        "PLACED" -> "नोंदवली"
                        "PACKED" -> "पॅक झाली"
                        "SHIPPED" -> "पाठवली"
                        "DELIVERED" -> "पोहोचली"
                        else -> order.status
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ऑर्डर #${order.orderNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                StatusPill(
                                    text = statusMr,
                                    containerColor = SuccessContainer,
                                    contentColor = SuccessGreen
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = order.itemsSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${order.itemCount} पुस्तके • ${order.phone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "₹${order.totalAmount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "पत्ता: ${order.shippingAddress}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailSheet(
    book: CatalogBook,
    displayPrice: Int,
    onDismiss: () -> Unit,
    onAddToCart: (CatalogBook) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                DrishtiAsyncImage(
                    resId = book.imageRes,
                    contentDescription = book.title,
                    modifier = Modifier
                        .size(width = 104.dp, height = 132.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    StatusPill(
                        text = "${book.examTrack.shortLabel} • ${book.format.label}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(book.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "प्रकाशन: ${book.author}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${book.pages} पाने • ${book.language}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("पुस्तकाविषयी माहिती", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                text = book.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))
            Text("प्रमुख वैशिष्ट्ये", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            book.highlights.forEach { point ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "₹$displayPrice",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "MRP ₹${book.mrp} • मोफत डिलिव्हरी",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        onAddToCart(book)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("sheet_add_to_cart_button")
                ) {
                    Icon(Icons.Default.ShoppingBag, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("कार्टमध्ये जोडा")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutSheet(
    cartItems: List<CartItem>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onPlaceOrder: (String, String, (String) -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val subtotal = cartItems.sumOf { it.unitPrice * it.quantity }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text("तुमचे पुस्तक कार्ट", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))

            if (cartItems.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.ShoppingBag,
                    title = "कार्ट रिकामे आहे",
                    subtitle = "ऑर्डर करण्यासाठी पुस्तके, PYQ संच किंवा तलाठी कॉम्बो कार्टमध्ये जोडा."
                )
            } else {
                cartItems.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "₹${item.unitPrice} प्रति नग",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onUpdateQty(item.bookId, (item.quantity - 1).toInt()) }) {
                                    Icon(Icons.Default.Remove, "संख्या कमी करा", modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = item.quantity.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onUpdateQty(item.bookId, (item.quantity + 1).toInt()) }) {
                                    Icon(Icons.Default.Add, "संख्या वाढवा", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; validationError = null },
                    label = { Text("डिलिव्हरी पत्ता (शहर, जिल्हा, पिनकोड)") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_address_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }; validationError = null },
                    label = { Text("मोबाईल क्रमांक") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_phone_input")
                )

                if (validationError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("एकूण रक्कम (मोफत डिलिव्हरी)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "₹$subtotal",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        when {
                            address.trim().length < 5 -> validationError = "कृपया पूर्ण डिलिव्हरी पत्ता टाका."
                            phone.trim().length < 7 -> validationError = "कृपया वैध मोबाईल क्रमांक टाका."
                            else -> onPlaceOrder(address.trim(), phone.trim()) { onDismiss() }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("place_order_button")
                ) {
                    Text(
                        text = if (isBusy) "ऑर्डर नोंदवत आहे..." else "ऑर्डर नोंदवा • ₹$subtotal",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
