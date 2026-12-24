#include "payload.h"

#include <stdarg.h>
#include <stdio.h>

/* Appends text at pos. Returns the new position, or -1 if the text does not fit
   or an earlier call failed. */
static int appendf(char *buf, size_t size, int pos, const char *fmt, ...)
{
    if (pos < 0 || (size_t)pos >= size)
    {
        return -1;
    }

    va_list args;
    va_start(args, fmt);
    int n = vsnprintf(buf + pos, size - (size_t)pos, fmt, args);
    va_end(args);

    if (n < 0 || (size_t)n >= size - (size_t)pos)
    {
        return -1;   /* the text would be cut */
    }
    return pos + n;
}

int payload_build_channels(char *buf, size_t size, const ChReading *readings, size_t count)
{
    int pos = appendf(buf, size, 0, "{\"channels\":[");

    for (size_t i = 0; i < count; i++)
    {
        pos = appendf(buf, size, pos,
                      "%s{\"dev\":%d,\"ch\":%d,\"status\":%d,\"raw\":%d}",
                      (i > 0) ? "," : "",
                      readings[i].dev,
                      readings[i].ch,
                      readings[i].status,
                      readings[i].raw);
    }

    return appendf(buf, size, pos, "]}\r\n");
}
