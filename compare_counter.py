with open('app/src/main/java/com/rooted/app/feature/home/HomeScreen.kt', 'r') as f:
    content = f.read()

# Find the CounterBlock function
idx = content.find('private fun CounterBlock(')
# Find the matching closing brace
brace_count = 0
start_idx = idx
for i in range(idx, len(content)):
    if content[i] == '{':
        brace_count += 1
    elif content[i] == '}':
        brace_count -= 1
        if brace_count == 0:
            end_idx = i + 1
            break

actual = content[start_idx:end_idx]
print('Actual length:', len(actual))

# Compare with expected
expected = '''private fun CounterBlock(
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

print('Expected length:', len(expected))

# Compare line by line
actual_lines = actual.split('\n')
expected_lines = expected.split('\n')

for i, (a, e) in enumerate(zip(actual_lines, expected_lines)):
    if a != e:
        print(f'Diff at line {i}:')
        print(f'  Actual: {a}')
        print(f'  Expected: {e}')
        break
else:
    if len(actual_lines) != len(expected_lines):
        print(f'Line count mismatch: actual={len(actual_lines)}, expected={len(expected_lines)}')
        for i in range(min(len(actual_lines), len(expected_lines)), max(len(actual_lines), len(expected_lines))):
            if i < len(actual_lines):
                print(f'Actual extra: {actual_lines[i]}')
            if i < len(expected_lines):
                print(f'Expected extra: {expected_lines[i]}')
    else:
        print('Perfect match!')