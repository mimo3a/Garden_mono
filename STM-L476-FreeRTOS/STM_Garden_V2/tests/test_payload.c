#include "check.h"
#include "payload.h"

#define BUF_SIZE 512   /* same as in SensorTask */

/* The exact line the firmware sends today for 2 ADS1115 with 4 channels each. */
static const char GOLDEN[] =
    "{\"channels\":["
    "{\"dev\":0,\"ch\":0,\"status\":0,\"raw\":8200},"
    "{\"dev\":0,\"ch\":1,\"status\":0,\"raw\":11800},"
    "{\"dev\":0,\"ch\":2,\"status\":0,\"raw\":14100},"
    "{\"dev\":0,\"ch\":3,\"status\":0,\"raw\":7600},"
    "{\"dev\":1,\"ch\":0,\"status\":0,\"raw\":0},"
    "{\"dev\":1,\"ch\":1,\"status\":0,\"raw\":32767},"
    "{\"dev\":1,\"ch\":2,\"status\":0,\"raw\":-12},"
    "{\"dev\":1,\"ch\":3,\"status\":0,\"raw\":12700}"
    "]}\r\n";

static const ChReading READINGS[8] = {
    { .dev = 0, .ch = 0, .status = 0, .raw = 8200 },
    { .dev = 0, .ch = 1, .status = 0, .raw = 11800 },
    { .dev = 0, .ch = 2, .status = 0, .raw = 14100 },
    { .dev = 0, .ch = 3, .status = 0, .raw = 7600 },
    { .dev = 1, .ch = 0, .status = 0, .raw = 0 },
    { .dev = 1, .ch = 1, .status = 0, .raw = 32767 },
    { .dev = 1, .ch = 2, .status = 0, .raw = -12 },
    { .dev = 1, .ch = 3, .status = 0, .raw = 12700 },
};

static void test_eight_channels(void)
{
    char buf[BUF_SIZE];
    int len = payload_build_channels(buf, sizeof(buf), READINGS, 8);
    CHECK(len == (int)strlen(GOLDEN));
    CHECK_STR(buf, GOLDEN);
}

static void test_channel_error(void)
{
    /* 3 = HAL_TIMEOUT: the other channel keeps its value */
    const ChReading readings[2] = {
        { .dev = 0, .ch = 0, .status = 3, .raw = -1 },
        { .dev = 0, .ch = 1, .status = 0, .raw = 11800 },
    };
    char buf[BUF_SIZE];
    int len = payload_build_channels(buf, sizeof(buf), readings, 2);
    CHECK(len > 0);
    CHECK_STR(buf, "{\"channels\":[{\"dev\":0,\"ch\":0,\"status\":3,\"raw\":-1},"
                   "{\"dev\":0,\"ch\":1,\"status\":0,\"raw\":11800}]}\r\n");
}

static void test_no_channels(void)
{
    char buf[BUF_SIZE];
    CHECK(payload_build_channels(buf, sizeof(buf), READINGS, 0) == 17);
    CHECK_STR(buf, "{\"channels\":[]}\r\n");
}

static void test_every_small_buffer_fails(void)
{
    /* A line that does not fit is an error, never a cut line. */
    char buf[BUF_SIZE];
    for (size_t size = 0; size <= strlen(GOLDEN); size++)
    {
        memset(buf, '#', sizeof(buf));
        CHECK(payload_build_channels(buf, size, READINGS, 8) == -1);
        CHECK(buf[size] == '#');   /* nothing written past the end */
    }
    CHECK(payload_build_channels(buf, strlen(GOLDEN) + 1, READINGS, 8) == (int)strlen(GOLDEN));
}

static void test_longest_line_fits(void)
{
    ChReading readings[8];
    for (int i = 0; i < 8; i++)
    {
        readings[i] = (ChReading){ .dev = 255, .ch = 255, .status = 255, .raw = -32768 };
    }
    char buf[BUF_SIZE];
    CHECK(payload_build_channels(buf, sizeof(buf), readings, 8) > 0);
}

int main(void)
{
    test_eight_channels();
    test_channel_error();
    test_no_channels();
    test_every_small_buffer_fails();
    test_longest_line_fits();
    return check_result();
}
