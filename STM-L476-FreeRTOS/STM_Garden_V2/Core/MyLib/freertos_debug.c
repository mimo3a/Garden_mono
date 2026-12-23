/* Debug support only: this FreeRTOS version no longer exports the symbol,
   and ST's RTOS proxy refers to it when it lists the tasks. */
#include "FreeRTOS.h"

const int uxTopUsedPriority __attribute__((used)) = configMAX_PRIORITIES - 1;
