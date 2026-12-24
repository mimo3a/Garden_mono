#ifndef CHECK_H
#define CHECK_H

/* Small checks for host tests. A failed check prints its line; the test goes on.
   Return check_result() from main(). */

#include <stdio.h>
#include <string.h>

static int check_failures = 0;

#define CHECK(cond)                                                       \
    do {                                                                  \
        if (!(cond)) {                                                    \
            printf("%s:%d: failed: %s\n", __FILE__, __LINE__, #cond);     \
            check_failures++;                                             \
        }                                                                 \
    } while (0)

#define CHECK_STR(actual, expected)                                       \
    do {                                                                  \
        const char *check_a = (actual);                                   \
        const char *check_e = (expected);                                 \
        if (strcmp(check_a, check_e) != 0) {                              \
            printf("%s:%d: strings differ\n  actual:   %s\n  expected: %s\n", \
                   __FILE__, __LINE__, check_a, check_e);                 \
            check_failures++;                                             \
        }                                                                 \
    } while (0)

static int check_result(void)
{
    if (check_failures == 0) {
        printf("OK\n");
        return 0;
    }
    printf("%d check(s) failed\n", check_failures);
    return 1;
}

#endif /* CHECK_H */
