#import "HRBridgeModule.h"

#import <OpenKuiklyIOSRender/NSObject+KR.h>

@implementation HRBridgeModule

@synthesize hr_rootView;

- (void)toast:(NSDictionary *)args {
    NSDictionary *params = [args[KR_PARAM_KEY] hr_stringToDictionary];
    NSString *content = params[@"content"] ?: @"";
    dispatch_async(dispatch_get_main_queue(), ^{
        UIView *root = self.hr_rootView;
        if (!root) {
            NSLog(@"KuiklyRender toast: %@", content);
            return;
        }
        UILabel *label = [[UILabel alloc] init];
        label.text = content;
        label.textColor = UIColor.whiteColor;
        label.backgroundColor = [[UIColor blackColor] colorWithAlphaComponent:0.8];
        label.font = [UIFont systemFontOfSize:14];
        label.textAlignment = NSTextAlignmentCenter;
        label.numberOfLines = 0;
        label.layer.cornerRadius = 8;
        label.clipsToBounds = YES;
        CGSize size = [label sizeThatFits:CGSizeMake(root.bounds.size.width - 48, CGFLOAT_MAX)];
        CGFloat width = MIN(MAX(size.width + 24, 80), root.bounds.size.width - 48);
        CGFloat height = MAX(size.height + 16, 36);
        label.frame = CGRectMake((root.bounds.size.width - width) / 2,
                                 root.bounds.size.height * 0.75,
                                 width,
                                 height);
        [root addSubview:label];
        dispatch_after(dispatch_time(DISPATCH_TIME_NOW, (int64_t)(2 * NSEC_PER_SEC)), dispatch_get_main_queue(), ^{
            [label removeFromSuperview];
        });
    });
}

@end
