
package com.wstrap.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wstrap.MainViewModel
import com.wstrap.ShizukuStatus
import com.wstrap.core.FastFlagCodec
import com.wstrap.core.FastFlagDefaults
import com.wstrap.core.FlagCatalog
import com.wstrap.core.FlagChoice
import com.wstrap.core.FlagToggle
import com.wstrap.core.K
import com.wstrap.core.Prefs

@Composable
fun GraphicsScreen(vm: MainViewModel) {

    val prefs = vm.prefs

    val ready = vm.shizuku == ShizukuStatus.READY

    val storedJson = prefs.str(
        K.IMPORTED_FASTFLAGS_JSON
    )

    val importedFlags = remember(storedJson) {
        FastFlagCodec.fromStored(storedJson)
    }

    // Системный выбор JSON-файла.
    val jsonPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.importFastFlags(uri)
        }
    }

    TabColumn {

        ScreenHeader(
            "Графика",
            "FastFlags и настройки Roblox"
        )

        // ---------- Информация ----------

        WsCard {
            CardTitle("Как работает WSTRAP")

            Note(
                "WSTRAP собирает все выбранные настройки " +
                    "в единый ClientAppSettings.json. " +
                    "Файл записывается через Shizuku по схеме " +
                    "FastStrap, проверяется чтением обратно, " +
                    "после чего Roblox перезапускается."
            )

            Spacer(Modifier.height(6.dp))

            Note(
                "Roblox может игнорировать неизвестные или " +
                    "недоступные флаги. Сам факт записи JSON " +
                    "не гарантирует, что игра применит каждый ключ."
            )
        }

        // ---------- Мой FastFlag ----------

        WsCard {

            CardTitle("Мой FastFlag Pack")

            Text(
                "${FastFlagDefaults.flags.size} встроенных флагов",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(6.dp))

            Note(
                "Твой присланный набор встроен непосредственно " +
                    "в WSTRAP и будет добавляться к общему JSON."
            )

            Spacer(Modifier.height(10.dp))

            ToggleRow(
                title = "Использовать мой набор",
                desc = "Включает или отключает все 35 встроенных флагов.",
                checked = prefs.bool(
                    K.USE_BASE_FASTFLAGS,
                    true
                )
            ) {
                prefs.setBool(
                    K.USE_BASE_FASTFLAGS,
                    it
                )
            }
        }

        // ---------- JSON Import ----------

        WsCard {

            CardTitle("Импорт FastFlags JSON")

            Text(
                "Импортировано: ${importedFlags.size}",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(6.dp))

            if (importedFlags.isNotEmpty()) {

                Note(
                    importedFlags.keys
                        .sorted()
                        .take(8)
                        .joinToString(", ") +
                        if (importedFlags.size > 8) {
                            " и ещё ${importedFlags.size - 8}"
                        } else {
                            ""
                        }
                )

                Spacer(Modifier.height(10.dp))
            }

            Row(Modifier.fillMaxWidth()) {

                WsButton(
                    text = "Импорт JSON",
                    modifier = Modifier.weight(1f)
                ) {
                    jsonPicker.launch(
                        arrayOf(
                            "application/json",
                            "text/json",
                            "text/plain",
                            "*/*"
                        )
                    )
                }

                Spacer(Modifier.width(10.dp))

                WsButton(
                    text = "Очистить",
                    modifier = Modifier.weight(1f),
                    primary = false,
                    enabled = importedFlags.isNotEmpty()
                ) {
                    vm.clearImportedFastFlags()
                }
            }

            if (vm.fastFlagMessage.isNotBlank()) {
                Spacer(Modifier.height(12.dp))

                Note(vm.fastFlagMessage)
            } else {
                Spacer(Modifier.height(10.dp))

                Note(
                    "Импортированные флаги сохраняются " +
                        "между перезапусками приложения. " +
                        "Они имеют приоритет при совпадении " +
                        "имён со встроенными настройками."
                )
            }
        }

        // ---------- Официальные настройки ----------

        WsCard {

            CardTitle("Разрешённые настройки")

            ToggleList(
                FlagCatalog.allowedToggles,
                prefs
            )

            Spacer(Modifier.height(12.dp))

            ChoiceList(
                FlagCatalog.allowedChoices,
                prefs
            )
        }

        // ---------- Bloxstrap ----------

        WsCard {

            CardTitle("Набор из Bloxstrap")

            Note(
                "Флаги из дополнительных подборок. " +
                    "Часть предназначена только для ПК."
            )

            Spacer(Modifier.height(6.dp))

            ToggleList(
                FlagCatalog.bloxToggles,
                prefs
            )
        }

        // ---------- Experimental ----------

        WsCard {

            CardTitle("Экспериментальные")

            Note(
                "Некоторые названия могут быть устаревшими. " +
                    "Их поддержка зависит от версии клиента."
            )

            Spacer(Modifier.height(6.dp))

            ToggleList(
                FlagCatalog.expToggles,
                prefs
            )
        }

        // ---------- Управление файлом ----------

        WsCard {

            CardTitle("ClientAppSettings.json")

            Note(
                if (ready) {
                    "Shizuku подключён. Можно применить " +
                        "полный объединённый набор или удалить файл."
                } else {
                    "Для записи и удаления файла требуется Shizuku."
                }
            )

            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth()) {

                WsButton(
                    text = "Применить",
                    modifier = Modifier.weight(1f),
                    enabled = ready
                ) {
                    vm.writeFlagsNow()
                }

                Spacer(Modifier.width(10.dp))

                WsButton(
                    text = "Удалить файл",
                    modifier = Modifier.weight(1f),
                    primary = false,
                    enabled = ready
                ) {
                    vm.clearFlagsNow()
                }
            }
        }
    }
}

// ---------- Список тумблеров ----------

@Composable
private fun ToggleList(
    list: List<FlagToggle>,
    prefs: Prefs
) {
    list.forEachIndexed { index, flag ->

        if (index > 0) {
            WsDivider()
        }

        ToggleRow(
            title = flag.title,
            desc = flag.desc,
            checked = prefs.bool(flag.id)
        ) {
            prefs.setBool(flag.id, it)
        }
    }
}

// ---------- Список вариантов ----------

@Composable
private fun ChoiceList(
    list: List<FlagChoice>,
    prefs: Prefs
) {
    list.forEachIndexed { index, choice ->

        if (index > 0) {
            Spacer(Modifier.height(16.dp))
        }

        Text(
            choice.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            choice.desc,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(8.dp))

        ChipRow(
            items = choice.labels.mapIndexed { itemIndex, label ->
                label to itemIndex
            },
            selected = prefs.int(choice.id, 0),
            onSelect = {
                prefs.setInt(choice.id, it)
            }
        )
    }
}
