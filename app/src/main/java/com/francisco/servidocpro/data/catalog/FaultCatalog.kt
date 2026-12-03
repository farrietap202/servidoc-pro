package com.francisco.servidocpro.data.catalog

import com.francisco.servidocpro.data.model.FaultCategory
import com.francisco.servidocpro.data.model.FaultTemplate
import com.francisco.servidocpro.data.model.GrammaticalGender
import com.francisco.servidocpro.data.model.LaptopComponent

/**
 * Catálogo determinístico y bilingüe (ES/EN) de componentes y fallas técnicas de laptops.
 */
object FaultCatalog {

    val components: List<LaptopComponent> = listOf(
        LaptopComponent(
            id = "motherboard",
            name = "Placa madre",
            nameEn = "System board (Motherboard)",
            shortName = "Placa madre",
            shortNameEn = "Motherboard",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "System Board / Motherboard",
            keywords = listOf("placa", "madre", "motherboard", "tarjeta madre", "mainboard", "system board", "mb")
        ),
        LaptopComponent(
            id = "display",
            name = "Pantalla LCD/LED",
            nameEn = "LCD/LED Display Panel",
            shortName = "Pantalla",
            shortNameEn = "Display",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Display Panel LCD/LED",
            keywords = listOf("pantalla", "display", "lcd", "led", "monitor", "panel", "screen")
        ),
        LaptopComponent(
            id = "video_flex",
            name = "Cable flex de video",
            nameEn = "Display flex cable (eDP)",
            shortName = "Flex video",
            shortNameEn = "Video flex",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "eDP Display Flex Cable",
            keywords = listOf("flex", "cable video", "edp", "lvds", "display cable")
        ),
        LaptopComponent(
            id = "keyboard",
            name = "Teclado",
            nameEn = "Keyboard",
            shortName = "Teclado",
            shortNameEn = "Keyboard",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Internal Keyboard",
            keywords = listOf("teclado", "keyboard", "teclas", "keys")
        ),
        LaptopComponent(
            id = "palmrest",
            name = "Palmrest (cubierta superior)",
            nameEn = "Palmrest (Top cover)",
            shortName = "Palmrest",
            shortNameEn = "Palmrest",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Top Cover / Palmrest",
            keywords = listOf("palmrest", "top cover", "cubierta superior", "reposamanos")
        ),
        LaptopComponent(
            id = "touchpad",
            name = "Touchpad",
            nameEn = "Touchpad",
            shortName = "Touchpad",
            shortNameEn = "Touchpad",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Touchpad Module",
            keywords = listOf("touchpad", "trackpad", "mouse", "cursor")
        ),
        LaptopComponent(
            id = "battery",
            name = "Batería interna",
            nameEn = "Internal battery",
            shortName = "Batería",
            shortNameEn = "Battery",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Internal Li-Ion Battery",
            keywords = listOf("bateria", "batería", "battery", "pila")
        ),
        LaptopComponent(
            id = "ac_adapter",
            name = "Cargador (Adaptador AC)",
            nameEn = "AC Power Adapter",
            shortName = "Cargador AC",
            shortNameEn = "AC Adapter",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "AC Power Adapter",
            keywords = listOf("cargador", "adaptador", "ac adapter", "charger", "fuente")
        ),
        LaptopComponent(
            id = "dc_jack",
            name = "Puerto de carga (DC Jack)",
            nameEn = "DC-In power jack",
            shortName = "DC Jack",
            shortNameEn = "DC Jack",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "DC-In Power Jack",
            keywords = listOf("dc jack", "puerto de carga", "conector de carga", "pin de carga", "charging port")
        ),
        LaptopComponent(
            id = "ssd",
            name = "Unidad SSD NVMe",
            nameEn = "NVMe SSD drive",
            shortName = "SSD / Disco",
            shortNameEn = "SSD Drive",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "NVMe Solid State Drive (SSD)",
            keywords = listOf("ssd", "nvme", "disco", "hdd", "almacenamiento", "m.2", "storage", "drive")
        ),
        LaptopComponent(
            id = "ram",
            name = "Módulo de memoria RAM",
            nameEn = "RAM memory module",
            shortName = "Memoria RAM",
            shortNameEn = "RAM Memory",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "SODIMM RAM Memory Module",
            keywords = listOf("ram", "memoria", "memory", "sodimm", "ddr4", "ddr5")
        ),
        LaptopComponent(
            id = "fan",
            name = "Ventilador (Fan)",
            nameEn = "Cooling fan",
            shortName = "Ventilador",
            shortNameEn = "Cooling Fan",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Thermal Cooling Fan",
            keywords = listOf("ventilador", "fan", "abanico", "cooler")
        ),
        LaptopComponent(
            id = "heatsink",
            name = "Disipador térmico",
            nameEn = "Thermal heatsink",
            shortName = "Disipador",
            shortNameEn = "Heatsink",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Thermal Heatsink Module",
            keywords = listOf("disipador", "heatsink", "termico", "pasta termica", "thermal")
        ),
        LaptopComponent(
            id = "wifi_card",
            name = "Tarjeta inalámbrica Wi-Fi/Bluetooth",
            nameEn = "Wi-Fi/Bluetooth wireless card",
            shortName = "Tarjeta Wi-Fi",
            shortNameEn = "Wi-Fi Card",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "WLAN Wi-Fi/BT Card",
            keywords = listOf("wifi", "wi-fi", "wlan", "bluetooth", "wireless", "red inalambrica")
        ),
        LaptopComponent(
            id = "wifi_antennas",
            name = "Antenas inalámbricas",
            nameEn = "Wireless antennas",
            shortName = "Antenas Wi-Fi",
            shortNameEn = "Wi-Fi Antennas",
            gender = GrammaticalGender.FEMININE_PLURAL,
            defaultPartDescription = "WLAN Antenna Kit",
            keywords = listOf("antena", "antenas", "antenna")
        ),
        LaptopComponent(
            id = "speakers",
            name = "Altavoces internos",
            nameEn = "Internal speakers",
            shortName = "Altavoces",
            shortNameEn = "Speakers",
            gender = GrammaticalGender.MASCULINE_PLURAL,
            defaultPartDescription = "Internal Speaker Kit",
            keywords = listOf("altavoces", "parlantes", "bocinas", "speakers", "audio")
        ),
        LaptopComponent(
            id = "webcam",
            name = "Cámara web y micrófono",
            nameEn = "Webcam and microphone module",
            shortName = "Cámara web",
            shortNameEn = "Webcam",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Webcam / Microphone Module",
            keywords = listOf("camara", "cámara", "webcam", "camera", "microfono", "micrófono", "mic")
        ),
        LaptopComponent(
            id = "hinges",
            name = "Bisagras de pantalla",
            nameEn = "Display hinges",
            shortName = "Bisagras",
            shortNameEn = "Hinges",
            gender = GrammaticalGender.FEMININE_PLURAL,
            defaultPartDescription = "Display Hinge Kit (L/R)",
            keywords = listOf("bisagra", "bisagras", "hinge", "hinges")
        ),
        LaptopComponent(
            id = "lcd_back_cover",
            name = "Tapa trasera de pantalla (Back Cover)",
            nameEn = "LCD back cover",
            shortName = "Back Cover",
            shortNameEn = "Back Cover",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "LCD Back Cover",
            keywords = listOf("tapa trasera", "back cover", "carcasa pantalla")
        ),
        LaptopComponent(
            id = "lcd_bezel",
            name = "Bisel de pantalla (Bezel)",
            nameEn = "LCD display bezel",
            shortName = "Bisel LCD",
            shortNameEn = "LCD Bezel",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "LCD Bezel",
            keywords = listOf("bisel", "bezel", "marco")
        ),
        LaptopComponent(
            id = "base_enclosure",
            name = "Carcasa inferior (Base Enclosure)",
            nameEn = "Base enclosure (Bottom cover)",
            shortName = "Base Enclosure",
            shortNameEn = "Base Enclosure",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Base Enclosure / Bottom Cover",
            keywords = listOf("carcasa inferior", "base", "bottom cover", "tapa inferior")
        ),
        LaptopComponent(
            id = "io_board",
            name = "Placa hija USB/Audio (I/O Board)",
            nameEn = "USB/Audio sub-board (I/O Board)",
            shortName = "Placa I/O",
            shortNameEn = "I/O Board",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "USB / Audio I/O Sub-Board",
            keywords = listOf("placa hija", "io board", "sub board", "puerto usb secundario")
        ),
        LaptopComponent(
            id = "fingerprint",
            name = "Lector de huellas digitales",
            nameEn = "Fingerprint reader",
            shortName = "Lector huellas",
            shortNameEn = "Fingerprint",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Fingerprint Reader Module",
            keywords = listOf("huella", "huellas", "fingerprint", "biometrico")
        ),
        LaptopComponent(
            id = "power_button",
            name = "Placa botón de encendido",
            nameEn = "Power button board",
            shortName = "Botón encendido",
            shortNameEn = "Power Button",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Power Button Board",
            keywords = listOf("boton encendido", "botón de encendido", "power button")
        )
    )

    val componentsById: Map<String, LaptopComponent> = components.associateBy { it.id }

    val faults: List<FaultTemplate> = listOf(
        // === ENERGÍA Y ENCENDIDO ===
        FaultTemplate(
            id = "no_power",
            title = "No enciende / Falta de energía",
            titleEn = "No power / Does not turn on",
            category = FaultCategory.POWER,
            reportTitle = "Falta de energía en el equipo",
            reportTitleEn = "No power on the device",
            faultDetail = "El equipo no enciende ni muestra señales de energía",
            faultDetailEn = "The device does not power on and shows no signs of electrical activity",
            diagnosis = "Al intentar encender el equipo, no presenta actividad eléctrica ni enciende",
            diagnosisEn = "Upon attempting to power on the device, it shows no electrical activity and fails to boot",
            verificationStep = "El equipo enciende correctamente y supera las pruebas UEFI del sistema",
            verificationStepEn = "The device powers on properly and passes system UEFI diagnostics",
            defaultComponentIds = listOf("motherboard"),
            keywords = listOf("no enciende", "no prende", "muerto", "sin energia", "falta de energia", "no power", "won't turn on")
        ),
        FaultTemplate(
            id = "no_post",
            title = "Enciende pero no hay POST / Sin video",
            titleEn = "Powers on but No POST / No video",
            category = FaultCategory.POWER,
            reportTitle = "El equipo enciende pero no completa POST ni muestra imagen",
            reportTitleEn = "Device powers on but fails to complete POST / No video",
            faultDetail = "El equipo enciende los indicadores LED y ventilador, pero permanece con pantalla negra sin completar POST",
            faultDetailEn = "LED indicators and fan turn on, but the screen remains black without completing POST",
            diagnosis = "Se valida que el equipo recibe energía pero no inicializa video ni completa la secuencia de arranque POST",
            diagnosisEn = "Verified that the unit receives power but fails to initialize video or complete the POST sequence",
            verificationStep = "El equipo completa POST correctamente, muestra imagen y supera las pruebas UEFI del sistema",
            verificationStepEn = "The device completes POST properly, displays video, and passes UEFI system diagnostics",
            defaultComponentIds = listOf("motherboard"),
            keywords = listOf("no post", "pantalla negra", "enciende pero no da video", "sin video", "no arranca", "black screen", "no video")
        ),
        FaultTemplate(
            id = "battery_not_charging",
            title = "Batería no carga / Degradada / Inflada",
            titleEn = "Battery not charging / Degraded / Swollen",
            category = FaultCategory.POWER,
            reportTitle = "Falla en el sistema de carga y batería",
            reportTitleEn = "Battery and charging system failure",
            faultDetail = "La batería no retiene carga, presenta degradación severa o deformación física",
            faultDetailEn = "The battery does not hold a charge, shows severe degradation, or is physically swollen",
            diagnosis = "Al ejecutar pruebas de energía y diagnóstico de batería, se confirma falla en las celdas y fallo en el ciclo de carga",
            diagnosisEn = "Power and battery diagnostics confirm cell failure and charging cycle malfunction",
            verificationStep = "La batería carga correctamente al 100%, mantiene autonomía estable y supera las pruebas de energía UEFI",
            verificationStepEn = "The battery charges properly to 100%, holds a stable charge, and passes UEFI power tests",
            defaultComponentIds = listOf("battery"),
            keywords = listOf("bateria", "no carga", "inflada", "descarga rapido", "pila", "battery", "swollen", "not charging")
        ),
        FaultTemplate(
            id = "ac_adapter_fault",
            title = "Cargador / Adaptador AC defectuoso",
            titleEn = "Faulty AC power adapter / Charger",
            category = FaultCategory.POWER,
            reportTitle = "Falla en adaptador de corriente AC",
            reportTitleEn = "AC power adapter failure",
            faultDetail = "El cargador no suministra energía al equipo o presenta intermitencia en el cable",
            faultDetailEn = "The AC adapter does not supply power to the device or has an intermittent cable connection",
            diagnosis = "Se verifica con voltímetro y prueba cruzada que el adaptador AC no entrega voltaje estable al equipo",
            diagnosisEn = "Cross-testing and voltage checks confirm the AC adapter does not deliver stable power",
            verificationStep = "El equipo reconoce el nuevo cargador AC, inicia carga normal y supera las pruebas de energía",
            verificationStepEn = "The device recognizes the new AC adapter, charges normally, and passes power tests",
            defaultComponentIds = listOf("ac_adapter"),
            keywords = listOf("cargador", "adaptador", "no pasa corriente", "cable cargador", "charger", "ac adapter")
        ),
        FaultTemplate(
            id = "dc_jack_damaged",
            title = "Puerto de carga (DC Jack / Tipo-C) dañado",
            titleEn = "Charging port (DC Jack / USB-C) damaged",
            category = FaultCategory.POWER,
            reportTitle = "Puerto de carga dañado o con falso contacto",
            reportTitleEn = "Damaged or loose charging port",
            faultDetail = "El puerto de alimentación presenta daño físico, holgura o no detecta el cargador al conectarlo",
            faultDetailEn = "The charging port is loose, physically damaged, or fails to detect the power adapter",
            diagnosis = "Al inspeccionar y probar el conector de carga, se confirma falla eléctrica/mecánica que impide el suministro de energía",
            diagnosisEn = "Inspection and testing of the power connector confirm electrical/mechanical failure preventing power delivery",
            verificationStep = "El puerto de carga reconoce el adaptador de forma firme y estable, cargando correctamente y superando pruebas UEFI",
            verificationStepEn = "The charging port firmly detects the adapter, charges properly, and passes UEFI tests",
            defaultComponentIds = listOf("dc_jack"),
            keywords = listOf("puerto de carga", "dc jack", "falso contacto", "no carga tipo c", "pin de carga", "charging port")
        ),

        // === PLACA MADRE Y PUERTOS ===
        FaultTemplate(
            id = "usb_port_damaged",
            title = "Puerto USB / HDMI / Tipo-C dañado en placa madre",
            titleEn = "Damaged USB / HDMI / USB-C port on motherboard",
            category = FaultCategory.MOTHERBOARD_PORTS,
            reportTitle = "Falla en puertos de conexión de la placa madre",
            reportTitleEn = "Failure on integrated motherboard ports",
            faultDetail = "Uno o más puertos integrados (USB, HDMI, USB-C o red) no reconocen dispositivos o presentan daño físico",
            faultDetailEn = "One or more integrated ports (USB, HDMI, USB-C, or LAN) fail to detect devices or are physically damaged",
            diagnosis = "Se realizan pruebas con periféricos conocidos funcionales y se confirma falla directa en los puertos integrados de la placa madre",
            diagnosisEn = "Testing with known-good peripherals confirms direct failure on the integrated motherboard ports",
            verificationStep = "Todos los puertos de conexión reconocen dispositivos correctamente y el equipo supera las pruebas UEFI del sistema",
            verificationStepEn = "All ports detect connected devices properly and the system passes UEFI diagnostics",
            defaultComponentIds = listOf("motherboard"),
            keywords = listOf("puerto", "usb", "hdmi", "tipo c", "usb-c", "thunderbolt", "ethernet", "rj45", "port")
        ),
        FaultTemplate(
            id = "io_board_fault",
            title = "Falla en placa hija USB / Audio (I/O Board)",
            titleEn = "USB / Audio I/O Sub-board failure",
            category = FaultCategory.MOTHERBOARD_PORTS,
            reportTitle = "Falla en puertos secundarios de la placa hija (I/O Board)",
            reportTitleEn = "Failure on secondary I/O sub-board ports",
            faultDetail = "Los puertos ubicados en el lateral secundario del equipo no responden o no detectan dispositivos",
            faultDetailEn = "Ports located on the secondary side of the device do not respond or fail to detect peripherals",
            diagnosis = "Se valida mediante pruebas de periféricos que el fallo está aislado en la placa hija de puertos secundarios",
            diagnosisEn = "Peripheral testing confirms the fault is isolated to the secondary I/O sub-board",
            verificationStep = "Los puertos de la placa hija operan con normalidad y el equipo supera las pruebas de diagnóstico",
            verificationStepEn = "All I/O sub-board ports operate normally and the device passes diagnostic tests",
            defaultComponentIds = listOf("io_board"),
            keywords = listOf("placa hija", "io board", "puerto lateral", "jack audio", "sub board")
        ),
        FaultTemplate(
            id = "random_shutdowns",
            title = "Apagados aleatorios / Reinicios inesperados",
            titleEn = "Random shutdowns / Unexpected restarts",
            category = FaultCategory.MOTHERBOARD_PORTS,
            reportTitle = "Apagados repentinos y reinicios inesperados del equipo",
            reportTitleEn = "Random shutdowns and unexpected system restarts",
            faultDetail = "El equipo se apaga o reinicia de forma inesperada durante la operación normal",
            faultDetailEn = "The device unexpectedly powers off or restarts during normal operation",
            diagnosis = "Tras ejecutar pruebas de estrés y diagnóstico de hardware, se identifica inestabilidad en los circuitos de alimentación de la placa madre",
            diagnosisEn = "Stress testing and hardware diagnostics identify instability in the motherboard power delivery circuits",
            verificationStep = "El equipo opera de forma continua y estable bajo carga y supera las pruebas UEFI del sistema",
            verificationStepEn = "The device operates continuously and stably under load and passes UEFI diagnostics",
            defaultComponentIds = listOf("motherboard"),
            keywords = listOf("se apaga solo", "reinicia", "apagado aleatorio", "shutdown", "restart", "inestable")
        ),

        // === PANTALLA Y VIDEO ===
        FaultTemplate(
            id = "screen_broken_lines",
            title = "Pantalla dañada / Líneas / Manchas / Parpadeo",
            titleEn = "Damaged display / Lines / Spots / Flickering",
            category = FaultCategory.DISPLAY,
            reportTitle = "Falla visual en la pantalla del equipo",
            reportTitleEn = "Visual defect on the device display",
            faultDetail = "La pantalla presenta líneas, manchas, parpadeo, píxeles muertos o daño en el panel",
            faultDetailEn = "The display shows lines, dark spots, flickering, dead pixels, or panel damage",
            diagnosis = "Al verificar salida de video externa y pruebas de diagnóstico LCD, se confirma defecto directo en el panel de pantalla",
            diagnosisEn = "External video verification and LCD diagnostics confirm a direct defect in the display panel",
            verificationStep = "La nueva pantalla muestra imagen nítida, brillo uniforme y supera las pruebas de video UEFI",
            verificationStepEn = "The new display shows a sharp image with uniform brightness and passes UEFI video tests",
            defaultComponentIds = listOf("display"),
            keywords = listOf("pantalla", "rayas", "lineas", "manchas", "parpadeo", "quebrada", "rota", "display", "screen", "flicker")
        ),
        FaultTemplate(
            id = "screen_no_backlight",
            title = "Pantalla sin retroiluminación / Cable flex dañado",
            titleEn = "No backlight / Faulty display flex cable",
            category = FaultCategory.DISPLAY,
            reportTitle = "Intermitencia de imagen o pérdida de retroiluminación en pantalla",
            reportTitleEn = "Intermittent image or loss of display backlight",
            faultDetail = "La imagen desaparece al mover la tapa o la pantalla permanece sin iluminación de fondo",
            faultDetailEn = "The image disappears when moving the lid or the display has no backlight illumination",
            diagnosis = "Se comprueba señal de video en monitor externo y se detecta fallo en el cable flex de video o panel LCD",
            diagnosisEn = "External monitor output verified; fault isolated to the display video flex cable or LCD panel",
            verificationStep = "La pantalla mantiene imagen y retroiluminación estable en todos los ángulos de apertura",
            verificationStepEn = "The display maintains a stable image and backlight across all lid opening angles",
            defaultComponentIds = listOf("video_flex"),
            keywords = listOf("retroiluminacion", "backlight", "al mover tapa", "flex", "parpadea al abrir")
        ),

        // === TECLADO Y TOUCHPAD ===
        FaultTemplate(
            id = "keyboard_fault",
            title = "Teclado con teclas que no responden / Repetidas",
            titleEn = "Keyboard with unresponsive or repeating keys",
            category = FaultCategory.INPUT,
            reportTitle = "Falla en el teclado integrado del equipo",
            reportTitleEn = "Built-in keyboard malfunction",
            faultDetail = "Varias teclas no responden, se quedan presionadas o escriben caracteres incorrectos",
            faultDetailEn = "Several keys do not respond, stick, or type incorrect characters",
            diagnosis = "Al ejecutar la prueba de diagnóstico de teclado en UEFI y sistema operativo, se confirma falla en la matriz del teclado",
            diagnosisEn = "UEFI and OS keyboard diagnostic tests confirm hardware failure in the keyboard matrix",
            verificationStep = "Todas las teclas responden con precisión y el teclado supera las pruebas de entrada UEFI",
            verificationStepEn = "All keys respond accurately and the keyboard passes UEFI input diagnostics",
            defaultComponentIds = listOf("keyboard"),
            keywords = listOf("teclado", "teclas", "no escribe", "tecla pegada", "keyboard", "keys")
        ),
        FaultTemplate(
            id = "touchpad_fault",
            title = "Touchpad no responde / Cursor errático",
            titleEn = "Touchpad unresponsive / Erratic cursor",
            category = FaultCategory.INPUT,
            reportTitle = "Falla en el touchpad integrado",
            reportTitleEn = "Built-in touchpad failure",
            faultDetail = "El puntero no responde al tacto, se mueve de forma errática o los botones del touchpad no funcionan",
            faultDetailEn = "The pointer does not respond to touch, moves erratically, or touchpad buttons fail",
            diagnosis = "Se descarta falla de controladores verificando en entorno UEFI y se confirma defecto de hardware en el módulo touchpad",
            diagnosisEn = "Driver issues ruled out in UEFI environment; hardware defect confirmed in the touchpad module",
            verificationStep = "El touchpad y sus botones responden con fluidez y precisión en UEFI y sistema operativo",
            verificationStepEn = "The touchpad and buttons respond smoothly and accurately in both UEFI and OS",
            defaultComponentIds = listOf("touchpad"),
            keywords = listOf("touchpad", "trackpad", "cursor", "mouse no sirve", "click")
        ),

        // === ALMACENAMIENTO Y RAM ===
        FaultTemplate(
            id = "ssd_failure",
            title = "Disco SSD no detectado / Error SMART / Sistema lento",
            titleEn = "SSD not detected / SMART error / Boot failure",
            category = FaultCategory.STORAGE_MEMORY,
            reportTitle = "Falla en la unidad de almacenamiento (SSD)",
            reportTitleEn = "Solid State Drive (SSD) failure",
            faultDetail = "El equipo muestra error de arranque (No Bootable Device), falla SMART o no detecta la unidad SSD",
            faultDetailEn = "The device displays a No Bootable Device error, SMART failure, or does not detect the SSD",
            diagnosis = "Al ejecutar diagnóstico de almacenamiento UEFI, la unidad presenta fallo de lectura/escritura o no es detectada por el sistema",
            diagnosisEn = "UEFI storage diagnostics show read/write failure or the drive is not detected by the system",
            verificationStep = "La nueva unidad SSD es reconocida correctamente, el sistema operativo arranca con normalidad y supera las pruebas UEFI",
            verificationStepEn = "The new SSD is properly recognized, the OS boots normally, and UEFI storage tests pass",
            defaultComponentIds = listOf("ssd"),
            keywords = listOf("ssd", "disco", "no bootable", "smart", "almacenamiento", "nvme", "hdd", "storage")
        ),
        FaultTemplate(
            id = "ram_failure",
            title = "Memoria RAM defectuosa / Pantallazos azules (BSOD)",
            titleEn = "Faulty RAM memory / Blue Screens (BSOD)",
            category = FaultCategory.STORAGE_MEMORY,
            reportTitle = "Falla en módulo de memoria RAM",
            reportTitleEn = "RAM memory module failure",
            faultDetail = "El equipo presenta pantallas azules (BSOD), bloqueos frecuentes o códigos de parpadeo por memoria",
            faultDetailEn = "The device experiences blue screens (BSOD), frequent freezes, or memory blink codes",
            diagnosis = "Durante el diagnóstico extensivo de memoria UEFI se detectan errores de lectura en el módulo de memoria RAM",
            diagnosisEn = "Extensive UEFI memory diagnostics detect read errors on the RAM memory module",
            verificationStep = "La memoria RAM es reconocida en su capacidad total y supera el diagnóstico completo de memoria UEFI",
            verificationStepEn = "RAM memory is detected at full capacity and passes complete UEFI memory diagnostics",
            defaultComponentIds = listOf("ram"),
            keywords = listOf("ram", "memoria", "pantallazo azul", "bsod", "pitidos", "memory", "blue screen")
        ),

        // === TÉRMICO, BISAGRAS Y CHASIS ===
        FaultTemplate(
            id = "fan_overheating",
            title = "Sobrecalentamiento / Ventilador ruidoso o detenido (Error 90B)",
            titleEn = "Overheating / Noisy or failed fan (Error 90B)",
            category = FaultCategory.THERMAL_CHASSIS,
            reportTitle = "Falla del ventilador térmico y sobrecalentamiento",
            reportTitleEn = "Cooling fan failure and overheating",
            faultDetail = "El ventilador emite ruido excesivo, no gira o el sistema muestra alerta térmica (Error 90B)",
            faultDetailEn = "The cooling fan makes excessive noise, fails to spin, or triggers a thermal alert (Error 90B)",
            diagnosis = "Se confirma obstrucción mecánica o falla del motor del ventilador con elevación anormal de temperatura del procesador",
            diagnosisEn = "Confirmed mechanical obstruction or fan motor failure causing abnormal CPU temperature spikes",
            verificationStep = "El ventilador opera silenciosamente, las temperaturas se mantienen en rango óptimo y supera las pruebas térmicas UEFI",
            verificationStepEn = "The cooling fan operates quietly, temperatures remain within optimal range, and UEFI thermal tests pass",
            defaultComponentIds = listOf("fan"),
            keywords = listOf("calienta", "sobrecalentamiento", "ventilador", "fan", "90b", "ruido", "abanico", "overheating")
        ),
        FaultTemplate(
            id = "hinges_chassis_broken",
            title = "Bisagras rotas / Carcasa abierta o dañada",
            titleEn = "Broken hinges / Separated or damaged chassis",
            category = FaultCategory.THERMAL_CHASSIS,
            reportTitle = "Daño mecánico en bisagras y/o estructura de carcasa",
            reportTitleEn = "Mechanical damage to hinges and/or chassis structure",
            faultDetail = "Las bisagras están trabadas o rotas, impidiendo abrir o cerrar la pantalla correctamente y separando la carcasa",
            faultDetailEn = "Hinges are stiff or broken, preventing proper lid operation and separating the display casing",
            diagnosis = "Mediante inspección física se confirma fractura en los anclajes de bisagras y/o cubierta de pantalla",
            diagnosisEn = "Physical inspection confirms fractured hinge mounts and/or display cover damage",
            verificationStep = "La apertura y cierre de la pantalla es suave y firme, sin separación de carcasa ni tensión en cables",
            verificationStepEn = "Lid opening and closing are smooth and firm, with no casing separation or cable tension",
            defaultComponentIds = listOf("hinges", "lcd_back_cover"),
            keywords = listOf("bisagra", "bisagras", "carcasa", "tapa rota", "bisel", "abierta", "quebrada", "hinge", "chassis")
        ),

        // === WI-FI, AUDIO Y CÁMARA ===
        FaultTemplate(
            id = "wifi_bluetooth_fault",
            title = "Sin Wi-Fi / Bluetooth no detectado / Señal débil",
            titleEn = "No Wi-Fi / Bluetooth missing / Weak signal",
            category = FaultCategory.CONNECTIVITY_MEDIA,
            reportTitle = "Falla en conectividad inalámbrica Wi-Fi / Bluetooth",
            reportTitleEn = "Wi-Fi / Bluetooth wireless connectivity failure",
            faultDetail = "El equipo no detecta redes Wi-Fi, pierde conexión constantemente o el módulo Bluetooth desaparece",
            faultDetailEn = "The device fails to detect Wi-Fi networks, drops connection repeatedly, or Bluetooth disappears",
            diagnosis = "Tras verificar controladores y administrador de dispositivos, se confirma falla de hardware en la tarjeta WLAN",
            diagnosisEn = "After verifying drivers and Device Manager, hardware failure is confirmed on the WLAN card",
            verificationStep = "El equipo se conecta de forma estable a redes Wi-Fi y dispositivos Bluetooth con señal óptima",
            verificationStepEn = "The device connects stably to Wi-Fi networks and Bluetooth devices with optimal signal strength",
            defaultComponentIds = listOf("wifi_card"),
            keywords = listOf("wifi", "wi-fi", "bluetooth", "internet", "red", "wlan", "inalambrico", "wireless")
        ),
        FaultTemplate(
            id = "speakers_audio_fault",
            title = "Sin audio / Altavoces distorsionados o con ruido",
            titleEn = "No audio / Distorted or crackling speakers",
            category = FaultCategory.CONNECTIVITY_MEDIA,
            reportTitle = "Falla en los altavoces internos del equipo",
            reportTitleEn = "Internal speakers audio failure",
            faultDetail = "Los altavoces no emiten sonido o presentan distorsión/vibración al reproducir audio",
            faultDetailEn = "Internal speakers produce no sound or exhibit distortion/crackling during playback",
            diagnosis = "Se valida audio correcto mediante audífonos externos y se confirma daño físico en los altavoces internos",
            diagnosisEn = "Audio verified working via external headphones; physical failure confirmed in internal speakers",
            verificationStep = "Los altavoces reproducen audio claro, sin distorsión en todos los niveles de volumen",
            verificationStepEn = "Internal speakers output clear, distortion-free audio at all volume levels",
            defaultComponentIds = listOf("speakers"),
            keywords = listOf("audio", "sonido", "altavoces", "parlantes", "bocinas", "distorsion", "no suena", "speakers", "sound")
        ),
        FaultTemplate(
            id = "webcam_mic_fault",
            title = "Cámara web o micrófono no funciona",
            titleEn = "Webcam or microphone not working",
            category = FaultCategory.CONNECTIVITY_MEDIA,
            reportTitle = "Falla en módulo de cámara web y/o micrófono integrado",
            reportTitleEn = "Integrated webcam and/or microphone module failure",
            faultDetail = "La cámara web no es detectada por las aplicaciones o el micrófono no capta audio",
            faultDetailEn = "The webcam is not detected by applications or the integrated microphone fails to capture audio",
            diagnosis = "Se verifican permisos, obturador de privacidad y controladores, confirmando falla en el módulo de cámara/micrófono",
            diagnosisEn = "Verified privacy shutter, permissions, and drivers; confirmed hardware failure on the webcam/mic module",
            verificationStep = "La cámara web muestra imagen nítida y el micrófono captura audio claramente en las pruebas realizadas",
            verificationStepEn = "The webcam displays a clear image and the microphone captures clean audio during testing",
            defaultComponentIds = listOf("webcam"),
            keywords = listOf("camara", "cámara", "webcam", "microfono", "videollamada", "teams", "zoom", "camera", "microphone")
        ),
        FaultTemplate(
            id = "fingerprint_fault",
            title = "Lector de huellas no funciona",
            titleEn = "Fingerprint reader not working",
            category = FaultCategory.CONNECTIVITY_MEDIA,
            reportTitle = "Falla en el sensor lector de huellas digitales",
            reportTitleEn = "Fingerprint sensor reader failure",
            faultDetail = "El equipo no reconoce el sensor biométrico o falla al registrar/validar huellas",
            faultDetailEn = "The device does not detect the biometric sensor or fails to enroll/verify fingerprints",
            diagnosis = "Se verifica estado del dispositivo en BIOS y sistema operativo, confirmando falla del módulo lector de huellas",
            diagnosisEn = "Checked device status in BIOS and OS; confirmed hardware failure on the fingerprint reader module",
            verificationStep = "El lector de huellas es detectado correctamente y valida la autenticación biométrica sin errores",
            verificationStepEn = "The fingerprint reader is detected properly and validates biometric authentication without errors",
            defaultComponentIds = listOf("fingerprint"),
            keywords = listOf("huella", "fingerprint", "biometrico", "biometric")
        ),

        // === SOFTWARE Y FIRMWARE ===
        FaultTemplate(
            id = "bios_firmware_recovery",
            title = "Actualización / Recuperación de BIOS y controladores",
            titleEn = "BIOS & driver update / firmware recovery",
            category = FaultCategory.SOFTWARE_FIRMWARE,
            reportTitle = "Falla de firmware BIOS / Actualización requerida",
            reportTitleEn = "BIOS firmware failure / Update required",
            faultDetail = "El equipo presenta errores de arranque de firmware, alertas de BIOS o incompatibilidad de controladores",
            faultDetailEn = "The device displays firmware boot errors, BIOS alerts, or driver incompatibilities",
            diagnosis = "Se identifica versión de BIOS desactualizada o corrupta que requiere recuperación y actualización oficial",
            diagnosisEn = "Identified outdated or corrupted BIOS firmware requiring official recovery and update",
            verificationStep = "El equipo inicia normalmente con la última versión de BIOS oficial y supera las pruebas UEFI del sistema",
            verificationStepEn = "The device boots normally with the latest official BIOS version and passes UEFI diagnostics",
            defaultComponentIds = emptyList(),
            customProcedureSteps = listOf(
                "Se realizó respaldo preventivo de configuración y diagnóstico inicial",
                "Se ejecutó la recuperación y actualización oficial del BIOS y controladores",
                "Se llevaron a cabo pruebas de funcionamiento y reinicios de verificación",
                "El equipo inicia normalmente con la última versión de BIOS oficial y supera las pruebas UEFI del sistema"
            ),
            customProcedureStepsEn = listOf(
                "Performed preventive configuration backup and initial diagnostics",
                "Executed official BIOS recovery/update and system driver updates",
                "Conducted functional testing and verification restarts",
                "The device boots normally with the latest official BIOS version and passes UEFI diagnostics"
            ),
            keywords = listOf("bios", "firmware", "actualizacion", "driver", "controlador", "tatuado", "update")
        ),
        FaultTemplate(
            id = "os_reinstall_recovery",
            title = "Restauración / Reinstalación de Sistema Operativo",
            titleEn = "Operating System recovery / reinstallation",
            category = FaultCategory.SOFTWARE_FIRMWARE,
            reportTitle = "Falla lógica en el sistema operativo",
            reportTitleEn = "Operating system logical failure",
            faultDetail = "El sistema operativo no inicia, presenta corrupción de archivos o errores críticos recurrentes",
            faultDetailEn = "The operating system fails to boot, has corrupted files, or experiences recurring critical errors",
            diagnosis = "Se verifica integridad física del hardware mediante pruebas UEFI satisfactorias y se confirma corrupción lógica del sistema operativo",
            diagnosisEn = "Hardware integrity verified via successful UEFI diagnostics; logical OS corruption confirmed",
            verificationStep = "El sistema operativo inicia correctamente con todos los controladores actualizados y el equipo supera las pruebas de funcionamiento",
            verificationStepEn = "The operating system boots properly with all updated drivers and the device passes functional tests",
            defaultComponentIds = emptyList(),
            customProcedureSteps = listOf(
                "Se ejecutaron pruebas de diagnóstico UEFI confirmando hardware en buen estado",
                "Se realizó la reinstalación limpia del sistema operativo y actualización de controladores",
                "Se llevaron a cabo pruebas de estabilidad y funcionamiento general",
                "El sistema operativo inicia correctamente con todos los controladores actualizados y el equipo supera las pruebas de funcionamiento"
            ),
            customProcedureStepsEn = listOf(
                "Executed UEFI diagnostic tests confirming all hardware is in good condition",
                "Performed clean OS reinstallation and updated all official drivers",
                "Conducted system stability and general functionality tests",
                "The operating system boots properly with all updated drivers and the device passes functional tests"
            ),
            keywords = listOf("windows", "sistema operativo", "formateo", "reinstalar", "so", "corrupto", "os", "reinstall")
        )
    )

    fun findFaultById(id: String): FaultTemplate =
        faults.firstOrNull { it.id == id } ?: faults.first()

    fun getDefaultComponentsFor(fault: FaultTemplate): List<LaptopComponent> =
        fault.defaultComponentIds.mapNotNull { componentsById[it] }
}
