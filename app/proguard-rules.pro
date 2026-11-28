# Reglas de ofuscacion / reduccion de codigo (R8) para el modo Release.
#
# La app no usa reflexion ni serializacion JSON, por lo que R8 puede ofuscar y
# reducir libremente las clases propias y de librerias.
#
# Se conservan los numeros de linea y se renombra el archivo fuente para poder
# interpretar los stack traces de fallos en produccion sin revelar rutas del
# proyecto.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
