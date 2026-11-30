const std = @import("std");
const assert = std.debug.assert;
const input = @embedFile("inputs/day-02/input.txt");

pub fn main() !void {
    var gpa = std.heap.GeneralPurposeAllocator(.{}){};
    const allocator = gpa.allocator();

    std.debug.print("Part1: {!}\n", .{part1(allocator)});
    _ = gpa.detectLeaks();

    std.debug.print("Part2: {!}\n", .{part2(allocator)});
    _ = gpa.detectLeaks();
}

fn parse(allocator: std.mem.Allocator) ![][]i32 {
    const lineCount = std.mem.count(u8, input, "\n");
    assert(lineCount > 0);

    var records = try allocator.alloc([]i32, lineCount);

    var idx: u32 = 0;
    var lines = std.mem.tokenizeAny(u8, input, "\n");
    while (lines.next()) |line| : (idx += 1) {
        var levels = std.mem.tokenizeScalar(u8, line, ' ');
        var r = std.ArrayList(i32).init(allocator);
        while (levels.next()) |token| {
            const parsed = try std.fmt.parseInt(i32, token, 10);
            try r.append(parsed);
        }
        records[idx] = try r.toOwnedSlice();
    }

    return records;
}

fn check(record: []i32, options: struct { skip: usize = std.math.maxInt(usize) }) bool {
    const State = enum { empty, pending, checking };

    var state: State = .empty;
    var prev: i32 = 0;
    var sign: i32 = 0;
    for (record, 0..) |level, idx| {
        std.log.debug("idx={}, state={}, prev={}, level={}", .{ idx, state, prev, level });
        if (idx == options.skip) continue;
        const delta = prev - level;
        if (state == .pending) {
            sign = std.math.sign(delta);
        }
        state = switch (state) {
            .empty => .pending,
            .pending => .checking,
            .checking => switch (sign * delta) {
                1...3 => .checking,
                else => return false,
            },
        };
        prev = level;
    }
    std.log.debug("good={any} (skip={})", .{ record, options.skip });
    return true;
}

fn part1(allocator: std.mem.Allocator) !u32 {
    const records = try parse(allocator);
    defer {
        for (records) |record| allocator.free(record);
        allocator.free(records);
    }

    var valid = @as(u32, 0);
    for (records) |record| {
        valid += @intFromBool(check(record, .{}));
    }
    return valid;
}

fn part2(_: std.mem.Allocator) !u32 {
    return error{NotImplemented}.NotImplemented;
}
