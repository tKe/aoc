const std = @import("std");
const assert = std.debug.assert;
const input = @embedFile("inputs/day-01/input.txt");

pub fn main() !void {
    var gpa = std.heap.GeneralPurposeAllocator(.{}){};
    const allocator = gpa.allocator();

    std.debug.print("Part1: {!}\n", .{part1(allocator)});
    std.debug.print("Part2: {!}\n", .{part2(allocator)});

    _ = gpa.detectLeaks();
}

fn parse(allocator: std.mem.Allocator) !struct { []u32, []u32 } {
    const lineCount = std.mem.count(u8, input, "\n");
    assert(lineCount > 0);

    var lefts = try allocator.alloc(u32, lineCount);
    var rights = try allocator.alloc(u32, lineCount);

    var idx: u32 = 0;
    var lines = std.mem.tokenizeAny(u8, input, "\n ");
    while (lines.next()) |token| : (idx += 1) {
        const parsed = try std.fmt.parseInt(u32, token, 10);
        if (idx % 2 == 0) lefts[idx / 2] = parsed else rights[idx / 2] = parsed;
    }

    std.mem.sortUnstable(u32, lefts, {}, std.sort.asc(u32));
    std.mem.sortUnstable(u32, rights, {}, std.sort.asc(u32));
    return .{ lefts, rights };
}

fn part1(allocator: std.mem.Allocator) !u32 {
    const lefts, const rights = try parse(allocator);
    defer allocator.free(lefts);
    defer allocator.free(rights);

    var sum: u32 = 0;
    for (lefts, rights) |left, right| {
        sum += @max(left, right) - @min(left, right);
    }

    return sum;
}

fn part2(allocator: std.mem.Allocator) !u32 {
    const lefts, const rights = try parse(allocator);
    defer allocator.free(lefts);
    defer allocator.free(rights);

    var sum: u32 = 0;
    var rightIdx: usize = 0;
    for (lefts) |left| {
        for (rightIdx..rights.len) |j| {
            if (rights[j] > left) break;
            if (rights[j] == left) sum += left;
            rightIdx = j;
        }
    }

    return sum;
}
