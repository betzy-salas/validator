# Validador dinámico 

Este proyecto tiene el objetivo de realizar una POC sobre las dependencias json-schema-validator; json-sKema para realizar un validador dinámico de datos en formato json que puede ser usado para validar request de una petición REST

### Ejecutar el servicio con los siguientes curl

### Esta primera petición usa la dependencia json-schema-validator
```
		<dependency>
			<groupId>com.networknt</groupId>
			<artifactId>json-schema-validator</artifactId>
			<version>1.5.5</version>
		</dependency>
```

```
curl --location 'http://localhost:8096/validate' \
--header 'Content-Type: application/json' \
--data '{
    "schema": {
        "$schema": "https://json-schema.org/draft/2020-12/schema",
        "type": "object",
        "required": [
            "monto",
            "cliente"
        ],
        "properties": {
            "monto": {
                "type": "number",
                "minimum": 0
            },
            "cliente": {
                "type": "object",
                "required": [
                    "tipoCliente"
                ],
                "properties": {
                    "tipoCliente": {
                        "enum": [
                            "PERSONA",
                            "EMPRESA"
                        ]
                    },
                    "documento": {
                        "type": "string"
                    },
                    "nit": {
                        "type": "string"
                    }
                },
                "allOf": [
                    {
                        "if": {
                            "properties": {
                                "tipoCliente": {
                                    "const": "EMPRESA"
                                }
                            }
                        },
                        "then": {
                            "required": [
                                "nit"
                            ]
                        },
                        "else": {
                            "required": [
                                "documento"
                            ]
                        }
                    }
                ]
            }
        },
        "additionalProperties": false
    },
    "payload": {
        "monto": 10,
        "cliente": {
            "tipoCliente": "PERSONA",
            "documento":"34"
        }
    }
}'
```
### Esta segunda petición usa la dependencia json-sKema
```
		<dependency>
			<groupId>com.github.erosb</groupId>
			<artifactId>json-sKema</artifactId>
			<version>0.27.0</version>
		</dependency>
```

```
curl --location 'http://localhost:8096/validate/validate' \
--header 'Content-Type: application/json' \
--data '{
    "schema": {
        "$schema": "https://json-schema.org/draft/2020-12/schema",
        "type": "object",
        "required": [
            "monto",
            "cliente"
        ],
        "properties": {
            "monto": {
                "type": "number",
                "minimum": 0
            },
            "cliente": {
                "type": "object",
                "required": [
                    "tipoCliente"
                ],
                "properties": {
                    "tipoCliente": {
                        "enum": [
                            "PERSONA",
                            "EMPRESA"
                        ]
                    },
                    "documento": {
                        "type": "integer"
                    },
                    "nit": {
                        "type": "string"
                    }
                },
                "allOf": [
                    {
                        "if": {
                            "properties": {
                                "tipoCliente": {
                                    "const": "EMPRESA"
                                }
                            }
                        },
                        "then": {
                            "required": [
                                "nit"
                            ]
                        },
                        "else": {
                            "required": [
                                "documento"
                            ]
                        }
                    }
                ]
            }
        },
        "additionalProperties": false
    },
    "payload": {
        "monto": -10,
        "cliente": {
            "tipoCliente": "PERSONA",
            "nit":"34",
            "document":"2"
        }
    }
}'
```
