#ifndef PAYLOAD_H
#define PAYLOAD_H

/* Builds the JSON line sent over UART. No HAL and no FreeRTOS here:
   tests/ compiles this module on a computer. */

#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef struct
{
    uint8_t dev;      /* ADS1115 index */
    uint8_t ch;       /* channel of this ADS1115, 0..3 */
    uint8_t status;   /* HAL_StatusTypeDef, 0 = OK */
    int16_t raw;      /* ADC counts, -1 if the read failed */
} ChReading;

/* Writes {"channels":[{...},...]}\r\n and a terminating zero to buf.
   Returns the length without the zero, or -1 if the line does not fit. */
int payload_build_channels(char *buf, size_t size, const ChReading *readings, size_t count);

#ifdef __cplusplus
}
#endif

#endif /* PAYLOAD_H */
