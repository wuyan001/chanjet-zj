package com.lsg.yongyou.dto;

import lombok.Data;

@Data
public class ResponseTicket {
	private String bookCode;
	private String msgType;
	private String requestId;
	private String appId;
	private BizContent bizContent;
	private String appKey;
	private String id;
	private String time;
	private String orgId;
	private String uniqueId;
	@Data
	public class BizContent{
		private String appTicket;
	}
}