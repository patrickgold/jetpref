/*
 * Copyright 2021 Patrick Goldinger
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.patrickgold.jetpref.datastore.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalViewConfiguration
import dev.patrickgold.jetpref.datastore.model.PreferenceData
import dev.patrickgold.jetpref.datastore.model.PreferenceDataEvaluator
import dev.patrickgold.jetpref.datastore.model.collectAsState
import kotlinx.coroutines.launch

/**
 * Material switch preference which provides a list item with a trailing switch.
 *
 * @param pref The boolean preference data entry from the datastore.
 * @param modifier Modifier to be applied to the underlying list item.
 * @param icon The [ImageVector] of the list entry.
 * @param iconSpaceReserved Whether the icon space should be reserved even if no icon is provided.
 * @param title The title of this preference, shown as the list item primary text (max 1 line).
 * @param summary The summary of this preference, shown as the list item secondary text (max 2 lines).
 * @param summaryOn The summary of this preference if the state is `true`. If this is specified it will override
 *  provided [summary]. Shown as the list item secondary text (max 2 lines).
 * @param summaryOff The summary of this preference if the state is `false`. If this is specified it will override
 *  provided [summary]. Shown as the list item secondary text (max 2 lines).
 * @param enabledIf Evaluator scope which allows to dynamically decide if this preference should be enabled (true) or
 *  disabled (false).
 * @param visibleIf Evaluator scope which allows to dynamically decide if this preference should be visible (true) or
 *  hidden (false).
 *
 * @since 0.1.0
 */
@Composable
fun SwitchPreference(
    pref: PreferenceData<Boolean>,
    modifier: Modifier = Modifier,
    shapes: ListItemShapes? = null,
    icon: ImageVector? = null,
    iconSpaceReserved: Boolean = LocalIconSpaceReserved.current,
    title: String,
    summary: String? = null,
    summaryOn: String? = null,
    summaryOff: String? = null,
    switchCheckedIcon: ImageVector? = LocalSwitchPrefIcons.current.checked,
    switchUncheckedIcon: ImageVector? = LocalSwitchPrefIcons.current.unchecked,
    enabledIf: PreferenceDataEvaluator = { true },
    visibleIf: PreferenceDataEvaluator = { true },
) {
    val scope = rememberCoroutineScope()
    val prefValue by pref.collectAsState()
    val checkedIcon = switchCheckedIcon ?: Icons.Filled.Check
    val uncheckedIcon = switchUncheckedIcon ?: Icons.Filled.Close

    Preference(
        onClick = {
            scope.launch { pref.set(!prefValue) }
        },
        modifier = modifier,
        shapes = shapes,
        icon = icon,
        iconSpaceReserved = iconSpaceReserved,
        title = title,
        summary =
            when {
                prefValue && summaryOn != null -> summaryOn
                !prefValue && summaryOff != null -> summaryOff
                summary != null -> summary
                else -> null
            },
        trailing = {
            Switch(
                modifier =
                    Modifier.size(
                        LocalViewConfiguration.current.minimumTouchTargetSize,
                    ),
                checked = prefValue,
                onCheckedChange = null,
                enabled = LocalIsPrefEnabled.current,
                thumbContent = {
                    Icon(
                        imageVector = if (prefValue) checkedIcon else uncheckedIcon,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                },
            )
        },
        enabledIf = enabledIf,
        visibleIf = visibleIf,
    )
}
