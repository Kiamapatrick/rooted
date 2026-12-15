with open('app/src/main/java/com/rooted/app/feature/home/HomeScreen.kt', 'r') as f:
    content = f.read()

old_counter = '''private fun CounterBlock(
    startMillis: Long,
    startDate: LocalDate,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onBeginAgainClick: () -> Unit
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startMillis) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val elapsed = elapsedSince(startMillis, now)
    val progress by animateFloatAsState(
        targetValue = (elapsed.hours * 3600 + elapsed.minutes * 60 + elapsed.seconds) / 86_400f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 900),
        label = "day_ring"
    )
    val trackColor = MaterialTheme.colorScheme.outline
    val ringColor = RootedTheme.colors.accent
    val formattedSince = remember(startDate) {
        startDate.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
    }

    Box(
        modifier = Modifier
            .size(240.dp)
            .clickable(onClickLabel = "Change start date", onClick = onClick)
            .semantics(mergeDescendants = true) {},
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            drawArc(trackColor, -90f, 360f, false, style = stroke)
            drawArc(ringColor, -90f, 360f * progress, false, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = elapsed.days.toString(),
                style = RootedTheme.type.displayCounter,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (elapsed.days == 1L) "day" else "days",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${elapsed.hours} hrs ${elapsed.minutes} min ${elapsed.seconds} s",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
    Spacer(modifier = Modifier.height(RootedSpacing.md))
    Text(
        text = encouragement(elapsed),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Text(
        text = "Since $formattedSince",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                onClickLabel = "Begin again",
                onClick = onBeginAgainClick
            )
            .padding(horizontal = RootedSpacing.lg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Begin again",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}'''

new_counter = '''@Composable
private fun CounterBlock(
    startMillis: Long,
    startDate: LocalDate,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onBeginAgainClick: () -> Unit
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startMillis) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val elapsed = elapsedSince(startMillis, now)
    val progress by animateFloatAsState(
        targetValue = (elapsed.hours * 3600 + elapsed.minutes * 60 + elapsed.seconds) / 86_400f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 900),
        label = "day_ring"
    )
    val trackColor = MaterialTheme.colorScheme.outline
    val ringColor = RootedTheme.colors.accent
    val formattedSince = remember(startDate) {
        startDate.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
    }

    val sweep = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) { sweep.animateTo(1f, tween(durationMillis = 900)) }

    val totalHours = elapsed.days * 24 + elapsed.hours
    val pulse = remember { Animatable(0f) }
    var lastHour by remember(startMillis) { mutableLongStateOf(totalHours) }
    LaunchedEffect(startMillis, totalHours) {
        val completedHour = totalHours > lastHour
        lastHour = totalHours
        if (completedHour && !reducedMotion) {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(durationMillis = 1600))
            pulse.snapTo(0f)
        }
    }

    Box(
        modifier = Modifier
            .size(200.dp)
            .clickable(onClickLabel = "Change start date", onClick = onClick)
            .semantics(mergeDescendants = true) {},
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            drawArc(trackColor, -90f, 360f, false, style = stroke)
            drawArc(ringColor, -90f, 360f * progress * sweep.value, false, style = stroke)
            val p = pulse.value
            if (p > 0f) {
                drawCircle(
                    color = ringColor.copy(alpha = 0.7f * (1f - p)),
                    radius = size.minDimension / 2f * (1f + 0.15f * p),
                    style = stroke
                )
            }
        }
        Column(
            modifier = Modifier.graphicsLayer {
                val bump = 1f + 0.12f * kotlin.math.sin(pulse.value * PI).toFloat()
                scaleX = bump
                scaleY = bump
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = elapsed.days.toString(),
                style = RootedTheme.type.displayCounter,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (elapsed.days == 1L) "day" else "days",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${elapsed.hours} hrs ${elapsed.minutes} min ${elapsed.seconds} s",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(modifier = Modifier.height(RootedSpacing.md))
    Text(
        text = encouragement(elapsed),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(RootedSpacing.sm))
    Text(
        text = "Since $formattedSince",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                onClickLabel = "Begin again",
                onClick = onBeginAgainClick
            )
            .padding(horizontal = RootedSpacing.lg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Begin again",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}'''

with open('app/src/main/java/com/rooted/app/feature/home/HomeScreen.kt', 'r') as f:
    content = f.read()

if old_counter in content:
    content = content.replace(old_counter, new_counter)
    with open('app/src/main/java/com/rooted/app/feature/home/HomeScreen.kt', 'w') as f:
        f.write(content)
    print('Replaced successfully!')
else:
    print('Old counter not found!')
    # Debug: find where they differ
    import difflib
    for i, (o, n) in enumerate(zip(old_counter.split('\n'), content.split('\n')[18990:18990+len(old_counter.split('\n'))])):
        if o != n:
            print(f'Diff at line {i}:')
            print(f'  Old: {o}')
            print(f'  New: {n}')
            break