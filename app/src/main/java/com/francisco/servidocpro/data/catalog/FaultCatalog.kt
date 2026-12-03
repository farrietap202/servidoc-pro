package com.francisco.servidocpro.data.catalog

import com.francisco.servidocpro.data.model.FaultCategory
import com.francisco.servidocpro.data.model.FaultTemplate
import com.francisco.servidocpro.data.model.GrammaticalGender
import com.francisco.servidocpro.data.model.LaptopComponent

/**
 * Catálogo determinístico y estandarizado de componentes y fallas técnicas de laptops.
 * Garantiza que cada falla seleccionada genere siempre la misma documentación exacta y consistente.
 */
object FaultCatalog {

    val components: List<LaptopComponent> = listOf(
        LaptopComponent(
            id = "motherboard",
            name = "Placa madre",
            shortName = "Placa madre",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "System Board / Placa Madre",
            keywords = listOf("placa", "madre", "motherboard", "tarjeta madre", "mainboard", "system board", "mb")
        ),
        LaptopComponent(
            id = "display",
            name = "Pantalla LCD/LED",
            shortName = "Pantalla",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Panel Display LCD/LED",
            keywords = listOf("pantalla", "display", "lcd", "led", "monitor", "panel")
        ),
        LaptopComponent(
            id = "video_flex",
            name = "Cable flex de video",
            shortName = "Flex video",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Cable Flex eDP / Video",
            keywords = listOf("flex", "cable video", "edp", "lvds")
        ),
        LaptopComponent(
            id = "keyboard",
            name = "Teclado",
            shortName = "Teclado",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Teclado Interno",
            keywords = listOf("teclado", "keyboard", "teclas")
        ),
        LaptopComponent(
            id = "palmrest",
            name = "Palmrest (cubierta superior)",
            shortName = "Palmrest",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Top Cover / Palmrest",
            keywords = listOf("palmrest", "top cover", "cubierta superior", "reposamanos")
        ),
        LaptopComponent(
            id = "touchpad",
            name = "Touchpad",
            shortName = "Touchpad",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Módulo Touchpad",
            keywords = listOf("touchpad", "trackpad", "mouse", "cursor")
        ),
        LaptopComponent(
            id = "battery",
            name = "Batería interna",
            shortName = "Batería",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Batería Interna Li-Ion",
            keywords = listOf("bateria", "batería", "battery", "pila")
        ),
        LaptopComponent(
            id = "ac_adapter",
            name = "Cargador (Adaptador AC)",
            shortName = "Cargador AC",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Adaptador AC / Cargador",
            keywords = listOf("cargador", "adaptador", "ac adapter", "fuente")
        ),
        LaptopComponent(
            id = "dc_jack",
            name = "Puerto de carga (DC Jack)",
            shortName = "DC Jack",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Conector DC-In / DC Jack",
            keywords = listOf("dc jack", "puerto de carga", "conector de carga", "pin de carga")
        ),
        LaptopComponent(
            id = "ssd",
            name = "Unidad SSD NVMe",
            shortName = "SSD / Disco",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Unidad de Estado Sólido SSD",
            keywords = listOf("ssd", "nvme", "disco", "hdd", "almacenamiento", "m.2")
        ),
        LaptopComponent(
            id = "ram",
            name = "Módulo de memoria RAM",
            shortName = "Memoria RAM",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Módulo Memoria RAM SODIMM",
            keywords = listOf("ram", "memoria", "sodimm", "ddr4", "ddr5")
        ),
        LaptopComponent(
            id = "fan",
            name = "Ventilador (Fan)",
            shortName = "Ventilador",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Ventilador Térmico / Cooling Fan",
            keywords = listOf("ventilador", "fan", "abanico", "cooler")
        ),
        LaptopComponent(
            id = "heatsink",
            name = "Disipador térmico",
            shortName = "Disipador",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Módulo Disipador Térmico",
            keywords = listOf("disipador", "heatsink", "termico", "pasta termica")
        ),
        LaptopComponent(
            id = "wifi_card",
            name = "Tarjeta inalámbrica Wi-Fi/Bluetooth",
            shortName = "Tarjeta Wi-Fi",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Tarjeta WLAN Wi-Fi/BT",
            keywords = listOf("wifi", "wi-fi", "wlan", "bluetooth", "red inalambrica")
        ),
        LaptopComponent(
            id = "wifi_antennas",
            name = "Antenas inalámbricas",
            shortName = "Antenas Wi-Fi",
            gender = GrammaticalGender.FEMININE_PLURAL,
            defaultPartDescription = "Kit de Antenas WLAN",
            keywords = listOf("antena", "antenas")
        ),
        LaptopComponent(
            id = "speakers",
            name = "Altavoces internos",
            shortName = "Altavoces",
            gender = GrammaticalGender.MASCULINE_PLURAL,
            defaultPartDescription = "Kit de Altavoces / Speakers",
            keywords = listOf("altavoces", "parlantes", "bocinas", "speakers", "audio")
        ),
        LaptopComponent(
            id = "webcam",
            name = "Cámara web y micrófono",
            shortName = "Cámara web",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Módulo Cámara Web / Mic",
            keywords = listOf("camara", "cámara", "webcam", "microfono", "micrófono")
        ),
        LaptopComponent(
            id = "hinges",
            name = "Bisagras de pantalla",
            shortName = "Bisagras",
            gender = GrammaticalGender.FEMININE_PLURAL,
            defaultPartDescription = "Kit de Bisagras (Izq/Der)",
            keywords = listOf("bisagra", "bisagras", "hinge", "hinges")
        ),
        LaptopComponent(
            id = "lcd_back_cover",
            name = "Tapa trasera de pantalla (Back Cover)",
            shortName = "Back Cover",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "LCD Back Cover",
            keywords = listOf("tapa trasera", "back cover", "carcasa pantalla")
        ),
        LaptopComponent(
            id = "lcd_bezel",
            name = "Bisel de pantalla (Bezel)",
            shortName = "Bisel LCD",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "LCD Bezel / Marco",
            keywords = listOf("bisel", "bezel", "marco")
        ),
        LaptopComponent(
            id = "base_enclosure",
            name = "Carcasa inferior (Base Enclosure)",
            shortName = "Base Enclosure",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Base Enclosure / Tapa Inferior",
            keywords = listOf("carcasa inferior", "base", "bottom cover", "tapa inferior")
        ),
        LaptopComponent(
            id = "io_board",
            name = "Placa hija USB/Audio (I/O Board)",
            shortName = "Placa I/O",
            gender = GrammaticalGender.FEMININE_SINGULAR,
            defaultPartDescription = "Sub-Board USB / Audio",
            keywords = listOf("placa hija", "io board", "sub board", "puerto usb secundario")
        ),
        LaptopComponent(
            id = "fingerprint",
            name = "Lector de huellas digitales",
            shortName = "Lector huellas",
            gender = GrammaticalGender.MASCULINE_SINGULAR,
            defaultPartDescription = "Módulo Fingerprint Reader",
            keywords = listOf("huella", "huellas", "fingerprint", "biometrico")
        ),
        LaptopComponent(
            id = "power_button",
            name = "Placa botón de encendido",
            shortName = "Botón encendido",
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
            category = FaultCategory.POWER,
            reportTitle = "Falta de energía en el equipo",
            faultDetail = "El equipo no enciende ni muestra señales de energía",
            diagnosis = "Al intentar encender el equipo, no presenta actividad eléctrica ni enciende",
            verificationStep = "El equipo enciende correctamente y supera las pruebas UEFI del sistema",
            defaultComponentIds = listOf("motherboard"),
            keywords = listOf("no enciende", "no prende", "muerto", "sin energia", "falta de energia", "no power")
        ),
        FaultTemplate(
            id = "no_post",
            title = "Enciende pero no hay POST / Sin video",
            category = FaultCategory.POWER,
            reportTitle = "El equipo enciende pero no completa POST ni muestra imagen",
            faultDetail = "El equipo enciende los indicadores LED y ventilador, pero permanece con pantalla negra sin completar POST",
            diagnosis = "Se valida que el equipo recibe energía pero no inicializa video ni completa la secuencia de arranque POST",
            verificationStep = "El equipo completa POST correctamente, muestra imagen y supera las pruebas UEFI del sistema",
            defaultComponentIds = listOf("motherboard"),
            keywords = listOf("no post", "pantalla negra", "enciende pero no da video", "sin video", "no arranca")
        ),
        FaultTemplate(
            id = "battery_not_charging",
            title = "Batería no carga / Degradada / Inflada",
            category = FaultCategory.POWER,
            reportTitle = "Falla en el sistema de carga y batería",
            faultDetail = "La batería no retiene carga, presenta degradación severa o deformación física",
            diagnosis = "Al ejecutar pruebas de energía y diagnóstico de batería, se confirma falla en las celdas y fallo en el ciclo de carga",
            verificationStep = "La batería carga correctamente al 100%, mantiene autonomía estable y supera las pruebas de energía UEFI",
            defaultComponentIds = listOf("battery"),
            keywords = listOf("bateria", "no carga", "inflada", "descarga rapido", "pila")
        ),
        FaultTemplate(
            id = "ac_adapter_fault",
            title = "Cargador / Adaptador AC defectuoso",
            category = FaultCategory.POWER,
            reportTitle = "Falla en adaptador de corriente AC",
            faultDetail = "El cargador no suministra energía al equipo o presenta intermitencia en el cable",
            diagnosis = "Se verifica con voltímetro y prueba cruzada que el adaptador AC no entrega voltaje estable al equipo",
            verificationStep = "El equipo reconoce el nuevo cargador AC, inicia carga normal y supera las pruebas de energía",
            defaultComponentIds = listOf("ac_adapter"),
            keywords = listOf("cargador", "adaptador", "no pasa corriente", "cable cargador")
        ),
        FaultTemplate(
            id = "dc_jack_damaged",
            title = "Puerto de carga (DC Jack / Tipo-C) dañado",
            category = FaultCategory.POWER,
            reportTitle = "Puerto de carga dañado o con falso contacto",
            faultDetail = "El puerto de alimentación presenta daño físico, holgura o no detecta el cargador al conectarlo",
            diagnosis = "Al inspeccionar y probar el conector de carga, se confirma falla eléctrica/mecánica que impide el suministro de energía",
            verificationStep = "El puerto de carga reconoce el adaptador de forma firme y estable, cargando correctamente y superando pruebas UEFI",
            defaultComponentIds = listOf("dc_jack"),
            keywords = listOf("puerto de carga", "dc jack", "falso contacto", "no carga tipo c", "pin de carga")
        ),

        // === PLACA MADRE Y PUERTOS ===
        FaultTemplate(
            id = "usb_port_damaged",
            title = "Puerto USB / HDMI / Tipo-C dañado en placa madre",
            category = FaultCategory.MOTHERBOARD_PORTS,
            reportTitle = "Falla en puertos de conexión de la placa madre",
            faultDetail = "Uno o más puertos integrados (USB, HDMI, USB-C o red) no reconocen dispositivos o presentan daño físico",
            diagnosis = "Se realizan pruebas con periféricos conocidos funcionales y se confirma falla directa en los puertos integrados de la placa madre",
            verificationStep = "Todos los puertos de conexión reconocen dispositivos correctamente y el equipo supera las pruebas UEFI del sistema",
            defaultComponentIds = listOf("motherboard"),
            keywords = listOf("puerto", "usb", "hdmi", "tipo c", "usb-c", "thunderbolt", "ethernet", "rj45")
        ),
        FaultTemplate(
            id = "io_board_fault",
            title = "Falla en placa hija USB / Audio (I/O Board)",
            category = FaultCategory.MOTHERBOARD_PORTS,
            reportTitle = "Falla en puertos secundarios de la placa hija (I/O Board)",
            faultDetail = "Los puertos ubicados en el lateral secundario del equipo no responden o no detectan dispositivos",
            diagnosis = "Se valida mediante pruebas de periféricos que el fallo está aislado en la placa hija de puertos secundarios",
            verificationStep = "Los puertos de la placa hija operan con normalidad y el equipo supera las pruebas de diagnóstico",
            defaultComponentIds = listOf("io_board"),
            keywords = listOf("placa hija", "io board", "puerto lateral", "jack audio")
        ),
        FaultTemplate(
            id = "random_shutdowns",
            title = "Apagados aleatorios / Reinicios inesperados",
            category = FaultCategory.MOTHERBOARD_PORTS,
            reportTitle = "Apagados repentinos y reinicios inesperados del equipo",
            faultDetail = "El equipo se apaga o reinicia de forma inesperada durante la operación normal",
            diagnosis = "Tras ejecutar pruebas de estrés y diagnóstico de hardware, se identifica inestabilidad en los circuitos de alimentación de la placa madre",
            verificationStep = "El equipo opera de forma continua y estable bajo carga y supera las pruebas UEFI del sistema",
            defaultComponentIds = listOf("motherboard"),
            keywords = listOf("se apaga solo", "reinicia", "apagado aleatorio", "pantallazo", "inestable")
        ),

        // === PANTALLA Y VIDEO ===
        FaultTemplate(
            id = "screen_broken_lines",
            title = "Pantalla dañada / Líneas / Manchas / Parpadeo",
            category = FaultCategory.DISPLAY,
            reportTitle = "Falla visual en la pantalla del equipo",
            faultDetail = "La pantalla presenta líneas, manchas, parpadeo, píxeles muertos o daño en el panel",
            diagnosis = "Al verificar salida de video externa y pruebas de diagnóstico LCD, se confirma defecto directo en el panel de pantalla",
            verificationStep = "La nueva pantalla muestra imagen nítida, brillo uniforme y supera las pruebas de video UEFI",
            defaultComponentIds = listOf("display"),
            keywords = listOf("pantalla", "rayas", "lineas", "manchas", "parpadeo", "quebrada", "rota", "display")
        ),
        FaultTemplate(
            id = "screen_no_backlight",
            title = "Pantalla sin retroiluminación / Cable flex dañado",
            category = FaultCategory.DISPLAY,
            reportTitle = "Intermitencia de imagen o pérdida de retroiluminación en pantalla",
            faultDetail = "La imagen desaparece al mover la tapa o la pantalla permanece sin iluminación de fondo",
            diagnosis = "Se comprueba señal de video en monitor externo y se detecta fallo en el cable flex de video o panel LCD",
            verificationStep = "La pantalla mantiene imagen y retroiluminación estable en todos los ángulos de apertura",
            defaultComponentIds = listOf("video_flex"),
            keywords = listOf("retroiluminacion", "backlight", "al mover tapa", "flex", "parpadea al abrir")
        ),

        // === TECLADO Y TOUCHPAD ===
        FaultTemplate(
            id = "keyboard_fault",
            title = "Teclado con teclas que no responden / Repetidas",
            category = FaultCategory.INPUT,
            reportTitle = "Falla en el teclado integrado del equipo",
            faultDetail = "Varias teclas no responden, se quedan presionadas o escriben caracteres incorrectos",
            diagnosis = "Al ejecutar la prueba de diagnóstico de teclado en UEFI y sistema operativo, se confirma falla en la matriz del teclado",
            verificationStep = "Todas las teclas responden con precisión y el teclado supera las pruebas de entrada UEFI",
            defaultComponentIds = listOf("keyboard"),
            keywords = listOf("teclado", "teclas", "no escribe", "tecla pegada", "keyboard")
        ),
        FaultTemplate(
            id = "touchpad_fault",
            title = "Touchpad no responde / Cursor errático",
            category = FaultCategory.INPUT,
            reportTitle = "Falla en el touchpad integrado",
            faultDetail = "El puntero no responde al tacto, se mueve de forma errática o los botones del touchpad no funcionan",
            diagnosis = "Se descarta falla de controladores verificando en entorno UEFI y se confirma defecto de hardware en el módulo touchpad",
            verificationStep = "El touchpad y sus botones responden con fluidez y precisión en UEFI y sistema operativo",
            defaultComponentIds = listOf("touchpad"),
            keywords = listOf("touchpad", "trackpad", "cursor", "mouse no sirve", "click")
        ),

        // === ALMACENAMIENTO Y RAM ===
        FaultTemplate(
            id = "ssd_failure",
            title = "Disco SSD no detectado / Error SMART / Sistema lento",
            category = FaultCategory.STORAGE_MEMORY,
            reportTitle = "Falla en la unidad de almacenamiento (SSD)",
            faultDetail = "El equipo muestra error de arranque (No Bootable Device), falla SMART o no detecta la unidad SSD",
            diagnosis = "Al ejecutar diagnóstico de almacenamiento UEFI, la unidad presenta fallo de lectura/escritura o no es detectada por el sistema",
            verificationStep = "La nueva unidad SSD es reconocida correctamente, el sistema operativo arranca con normalidad y supera las pruebas UEFI",
            defaultComponentIds = listOf("ssd"),
            keywords = listOf("ssd", "disco", "no bootable", "smart", "almacenamiento", "nvme", "hdd")
        ),
        FaultTemplate(
            id = "ram_failure",
            title = "Memoria RAM defectuosa / Pantallazos azules (BSOD)",
            category = FaultCategory.STORAGE_MEMORY,
            reportTitle = "Falla en módulo de memoria RAM",
            faultDetail = "El equipo presenta pantallas azules (BSOD), bloqueos frecuentes o códigos de parpadeo por memoria",
            diagnosis = "Durante el diagnóstico extensivo de memoria UEFI se detectan errores de lectura en el módulo de memoria RAM",
            verificationStep = "La memoria RAM es reconocida en su capacidad total y supera el diagnóstico completo de memoria UEFI",
            defaultComponentIds = listOf("ram"),
            keywords = listOf("ram", "memoria", "pantallazo azul", "bsod", "pitidos", "bloq")
        ),

        // === TÉRMICO, BISAGRAS Y CHASIS ===
        FaultTemplate(
            id = "fan_overheating",
            title = "Sobrecalentamiento / Ventilador ruidoso o detenido (Error 90B)",
            category = FaultCategory.THERMAL_CHASSIS,
            reportTitle = "Falla del ventilador térmico y sobrecalentamiento",
            faultDetail = "El ventilador emite ruido excesivo, no gira o el sistema muestra alerta térmica (Error 90B)",
            diagnosis = "Se confirma obstrucción mecánica o falla del motor del ventilador con elevación anormal de temperatura del procesador",
            verificationStep = "El ventilador opera silenciosamente, las temperaturas se mantienen en rango óptimo y supera las pruebas térmicas UEFI",
            defaultComponentIds = listOf("fan"),
            keywords = listOf("calienta", "sobrecalentamiento", "ventilador", "fan", "90b", "ruido", "abanico")
        ),
        FaultTemplate(
            id = "hinges_chassis_broken",
            title = "Bisagras rotas / Carcasa abierta o dañada",
            category = FaultCategory.THERMAL_CHASSIS,
            reportTitle = "Daño mecánico en bisagras y/o estructura de carcasa",
            faultDetail = "Las bisagras están trabadas o rotas, impidiendo abrir o cerrar la pantalla correctamente y separando la carcasa",
            diagnosis = "Mediante inspección física se confirma fractura en los anclajes de bisagras y/o cubierta de pantalla",
            verificationStep = "La apertura y cierre de la pantalla es suave y firme, sin separación de carcasa ni tensión en cables",
            defaultComponentIds = listOf("hinges", "lcd_back_cover"),
            keywords = listOf("bisagra", "bisagras", "carcasa", "tapa rota", "bisel", "abierta", "quebrada")
        ),

        // === WI-FI, AUDIO Y CÁMARA ===
        FaultTemplate(
            id = "wifi_bluetooth_fault",
            title = "Sin Wi-Fi / Bluetooth no detectado / Señal débil",
            category = FaultCategory.CONNECTIVITY_MEDIA,
            reportTitle = "Falla en conectividad inalámbrica Wi-Fi / Bluetooth",
            faultDetail = "El equipo no detecta redes Wi-Fi, pierde conexión constantemente o el módulo Bluetooth desaparece",
            diagnosis = "Tras verificar controladores y administrador de dispositivos, se confirma falla de hardware en la tarjeta WLAN",
            verificationStep = "El equipo se conecta de forma estable a redes Wi-Fi y dispositivos Bluetooth con señal óptima",
            defaultComponentIds = listOf("wifi_card"),
            keywords = listOf("wifi", "wi-fi", "bluetooth", "internet", "red", "wlan", "inalambrico")
        ),
        FaultTemplate(
            id = "speakers_audio_fault",
            title = "Sin audio / Altavoces distorsionados o con ruido",
            category = FaultCategory.CONNECTIVITY_MEDIA,
            reportTitle = "Falla en los altavoces internos del equipo",
            faultDetail = "Los altavoces no emiten sonido o presentan distorsión/vibración al reproducir audio",
            diagnosis = "Se valida audio correcto mediante audífonos externos y se confirma daño físico en los altavoces internos",
            verificationStep = "Los altavoces reproducen audio claro, sin distorsión en todos los niveles de volumen",
            defaultComponentIds = listOf("speakers"),
            keywords = listOf("audio", "sonido", "altavoces", "parlantes", "bocinas", "distorsion", "no suena")
        ),
        FaultTemplate(
            id = "webcam_mic_fault",
            title = "Cámara web o micrófono no funciona",
            category = FaultCategory.CONNECTIVITY_MEDIA,
            reportTitle = "Falla en módulo de cámara web y/o micrófono integrado",
            faultDetail = "La cámara web no es detectada por las aplicaciones o el micrófono no capta audio",
            diagnosis = "Se verifican permisos, obturador de privacidad y controladores, confirmando falla en el módulo de cámara/micrófono",
            verificationStep = "La cámara web muestra imagen nítida y el micrófono captura audio claramente en las pruebas realizadas",
            defaultComponentIds = listOf("webcam"),
            keywords = listOf("camara", "cámara", "webcam", "microfono", "videollamada", "teams", "zoom")
        ),
        FaultTemplate(
            id = "fingerprint_fault",
            title = "Lector de huellas no funciona",
            category = FaultCategory.CONNECTIVITY_MEDIA,
            reportTitle = "Falla en el sensor lector de huellas digitales",
            faultDetail = "El equipo no reconoce el sensor biométrico o falla al registrar/validar huellas",
            diagnosis = "Se verifica estado del dispositivo en BIOS y sistema operativo, confirmando falla del módulo lector de huellas",
            verificationStep = "El lector de huellas es detectado correctamente y valida la autenticación biométrica sin errores",
            defaultComponentIds = listOf("fingerprint"),
            keywords = listOf("huella", "fingerprint", "biometrico")
        ),

        // === SOFTWARE Y FIRMWARE ===
        FaultTemplate(
            id = "bios_firmware_recovery",
            title = "Actualización / Recuperación de BIOS y controladores",
            category = FaultCategory.SOFTWARE_FIRMWARE,
            reportTitle = "Falla de firmware BIOS / Actualización requerida",
            faultDetail = "El equipo presenta errores de arranque de firmware, alertas de BIOS o incompatibilidad de controladores",
            diagnosis = "Se identifica versión de BIOS desactualizada o corrupta que requiere recuperación y actualización oficial",
            verificationStep = "El equipo inicia normalmente con la última versión de BIOS oficial y supera las pruebas UEFI del sistema",
            defaultComponentIds = emptyList(),
            customProcedureSteps = listOf(
                "Se realizó respaldo preventivo de configuración y diagnóstico inicial",
                "Se ejecutó la recuperación y actualización oficial del BIOS y controladores",
                "Se llevaron a cabo pruebas de funcionamiento y reinicios de verificación",
                "El equipo inicia normalmente con la última versión de BIOS oficial y supera las pruebas UEFI del sistema"
            ),
            keywords = listOf("bios", "firmware", "actualizacion", "driver", "controlador", "tatuado")
        ),
        FaultTemplate(
            id = "os_reinstall_recovery",
            title = "Restauración / Reinstalación de Sistema Operativo",
            category = FaultCategory.SOFTWARE_FIRMWARE,
            reportTitle = "Falla lógica en el sistema operativo",
            faultDetail = "El sistema operativo no inicia, presenta corrupción de archivos o errores críticos recurrentes",
            diagnosis = "Se verifica integridad física del hardware mediante pruebas UEFI satisfactorias y se confirma corrupción lógica del sistema operativo",
            verificationStep = "El sistema operativo inicia correctamente con todos los controladores actualizados y el equipo supera las pruebas de funcionamiento",
            defaultComponentIds = emptyList(),
            customProcedureSteps = listOf(
                "Se ejecutaron pruebas de diagnóstico UEFI confirmando hardware en buen estado",
                "Se realizó la reinstalación limpia del sistema operativo y actualización de controladores",
                "Se llevaron a cabo pruebas de estabilidad y funcionamiento general",
                "El sistema operativo inicia correctamente con todos los controladores actualizados y el equipo supera las pruebas de funcionamiento"
            ),
            keywords = listOf("windows", "sistema operativo", "formateo", "reinstalar", "so", "corrupto")
        ),

        // === CID / DAÑO INDUCIDO POR EL CLIENTE ===
        FaultTemplate(
            id = "cid_liquid_damage",
            title = "CID - Derrame de líquido (Anula garantía)",
            category = FaultCategory.CID,
            reportTitle = "Daño inducido por el cliente (CID) ocasionado por derrame de líquido",
            faultDetail = "El equipo presenta evidencia física de derrame de líquido / corrosión / sulfatación en componentes internos",
            diagnosis = "Durante la inspección técnica se constata evidente daño ocasionado por derrame de líquido (CID); no se realiza reemplazo de partes y se anula la garantía correspondiente",
            verificationStep = "Se entrega el equipo al cliente en las mismas condiciones recibidas, informando la anulación de garantía por CID",
            defaultComponentIds = emptyList(),
            customProcedureSteps = listOf(
                "Se realizó inspección física e interna del equipo documentando evidencia fotográfica",
                "Se constató daño evidente ocasionado por derrame de líquido / sulfatación (CID)",
                "No se efectuó cambio de partes y se procedió a anular la garantía por evidente daño ocasionado",
                "Se ensambló nuevamente el equipo y se notificó al cliente la resolución de garantía por CID"
            ),
            noComponentsText = "No aplica (parte no reemplazada por CID / anulación de garantía)",
            defaultClientConfirmation = "Se informa al cliente sobre el daño ocasionado por derrame de líquido (CID) y la anulación de garantía correspondiente; el cliente verifica la entrega del equipo.",
            keywords = listOf("cid", "liquido", "líquido", "derrame", "agua", "cafe", "café", "mojado", "humedad", "sulfatacion", "corrosion", "anula garantia", "daño ocasionado")
        )
    )

    fun findFaultById(id: String): FaultTemplate =
        faults.firstOrNull { it.id == id } ?: faults.first()

    fun getDefaultComponentsFor(fault: FaultTemplate): List<LaptopComponent> =
        fault.defaultComponentIds.mapNotNull { componentsById[it] }
}
